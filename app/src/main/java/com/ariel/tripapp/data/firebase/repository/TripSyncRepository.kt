package com.ariel.tripapp.data.firebase.repository

import com.ariel.tripapp.data.dao.TripDao
import com.ariel.tripapp.data.firebase.services.TripFirebaseService
import com.ariel.tripapp.data.dao.UserTripCrossRefDao // Keep this, might be used elsewhere or by other sync repos
import com.ariel.tripapp.data.entities.Trip
import com.ariel.tripapp.data.firebase.services.UserTripCrossRefFirebaseService // Added import
import com.ariel.tripapp.ui.login.data.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first // Added import
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripSyncRepository @Inject constructor(
    private val tripDao: TripDao,
    private val firebase: TripFirebaseService,
    private val crossRefDao: UserTripCrossRefDao, // Kept, as per instructions for other DI
    private val userTripCrossRefFirebaseService: UserTripCrossRefFirebaseService, // Added
    sessionManager: SessionManager
) {
    private var lastCloud: List<Trip> = emptyList() // Stores trips for the current user
    private val scope = CoroutineScope(Dispatchers.IO)

    suspend fun syncTripsAndRelatedDataForUser(userId: Int) = withContext(Dispatchers.IO) {
        try {
            // This is the "Initial Pull Logic" moved from the init block
            // Fetch trips for the current user from Firebase
            val cloudUserTrips = firebase.getTripsForUser(userId, userTripCrossRefFirebaseService)

            // Get current local trips for the user
            val localUserTrips = tripDao.getTripsForUserFlow(userId).first()

            // Identify trips to delete from local storage
            val tripsToDelete = localUserTrips.filterNot { localTrip ->
                cloudUserTrips.any { cloudTrip -> cloudTrip.tripId == localTrip.tripId }
            }
            tripsToDelete.forEach { tripDao.deleteTrip(it) } // Using deleteTrip(Trip) as deleteById might need object

            // Insert or update trips fetched from Firebase
            cloudUserTrips.forEach { tripDao.insertTrip(it) }

            lastCloud = cloudUserTrips // Update lastCloud, relevant if a listener is later set up
            println("TripSyncRepository: Successfully synced trips for user $userId. Fetched ${cloudUserTrips.size}, deleted ${tripsToDelete.size}.")
        } catch (e: Exception) {
            // Log error
            println("Error in TripSyncRepository.syncTripsAndRelatedDataForUser for userId $userId: ${e.message}")
            // Optionally rethrow or handle as per application's error strategy
        }
        // Note: The listener setup logic remains commented out in the init block and is not moved here.
    }

    fun observeLocalAndPush(scope: CoroutineScope) {
        var lastLocal: List<Trip> = emptyList()
        tripDao.getAllTripsFlow()
            .distinctUntilChanged()
            .onEach { current ->
                val removed = lastLocal.map { it.tripId }.toSet() - current.map { it.tripId }.toSet()
                removed.forEach { firebase.delete(it) }
                current.forEach { firebase.save(it) }
                lastLocal = current
            }
            .launchIn(scope)
    }

    suspend fun add(trip: Trip) {
        tripDao.insertTrip(trip)
        firebase.save(trip)
    }

    suspend fun remove(trip: Trip) {
        tripDao.deleteTrip(trip)
        firebase.delete(trip.tripId)
    }
}

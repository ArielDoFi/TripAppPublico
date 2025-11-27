package com.ariel.tripapp.data.firebase.repository

import com.ariel.tripapp.data.dao.ItineraryEventDao
import com.ariel.tripapp.data.dao.TripDao // Added import
import com.ariel.tripapp.data.entities.ItineraryEvent
import com.ariel.tripapp.data.firebase.services.ItineraryEventFirebaseService
import com.ariel.tripapp.ui.login.data.session.SessionManager // Added import
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.* // Added import for first, filterNotNull, distinctUntilChanged, onEach, launchIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ItineraryEventSyncRepository @Inject constructor(
    private val eventDao: ItineraryEventDao,
    private val firebase: ItineraryEventFirebaseService,
    private val sessionManager: SessionManager, // Added
    private val tripDao: TripDao // Added
) {
    private val scope = CoroutineScope(Dispatchers.IO) // Already exists

    init {
    }

    suspend fun syncEventsForUser(userId: Int) = withContext(Dispatchers.IO) {
        try {
            // This is the "Initial Pull Logic" moved from the init block
            // 1. Get relevant trip IDs from user's current trips
            val userTrips = tripDao.getTripsForUserFlow(userId).first()
            val relevantTripIds = userTrips.map { it.tripId }.distinct().filter { it != 0 }

            // 2. Fetch these specific events from Firebase
            val cloudEvents = if (relevantTripIds.isNotEmpty()) {
                firebase.fetchEventsForTripIds(relevantTripIds)
            } else {
                emptyList()
            }

            // 3. Sync with local DAO
            if (relevantTripIds.isNotEmpty()) {
                val localRelevantEvents = eventDao.getEventsForTripIds(relevantTripIds)
                val eventsToDelete = localRelevantEvents.filterNot { localEvent ->
                    cloudEvents.any { cloudEvent -> cloudEvent.id == localEvent.id }
                }
                eventsToDelete.forEach { eventDao.delete(it) }
                println("ItineraryEventSyncRepository: Deleted ${eventsToDelete.size} events for user $userId within relevant trips.")
            } else {
                // If user has no relevant trips, we fetched no cloud events.
                // Consider if any local events should be cleaned up if they are strictly tied to user's trips.
                // For now, if relevantTripIds is empty, no specific deletion occurs here based on this scope.
                println("ItineraryEventSyncRepository: User $userId has no relevant trips, no specific events to delete based on current trip list.")
            }

            // Upsert the events fetched from cloud
            if (cloudEvents.isNotEmpty()) {
                cloudEvents.forEach { eventDao.upsert(it) }
            }
            println("ItineraryEventSyncRepository: Successfully synced events for user $userId. Fetched ${cloudEvents.size}.")

        } catch (e: Exception) {
            // Log error
            println("Error in ItineraryEventSyncRepository.syncEventsForUser for userId $userId: ${e.message}")
        }
    }

    // observeLocalAndPush can remain for now, but its global nature needs review for multi-user scenarios.
    fun observeLocalAndPush(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            eventDao.getAllEventsFlow()
                .onEach { list ->
                    list.forEach { firebase.save(it) }
                }
                .launchIn(scope) // Use launchIn for consistency
        }
    }

    // add and remove methods can remain as they are for direct user actions
    suspend fun add(event: ItineraryEvent) {
        eventDao.upsert(event)
        firebase.save(event)
    }
    suspend fun remove(event: ItineraryEvent) {
        eventDao.delete(event)
        firebase.delete(event.id)
    }
}

package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.*
import com.example.data.repository.AppRepository
import com.example.data.repository.SmartTripPlanResult
import com.example.data.repository.SurpriseTripPlanResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(private val repository: AppRepository) : ViewModel() {

    // --- State Observables from DB ---
    val experiences: StateFlow<List<LocalExperience>> = repository.allExperiences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<BookedExperience>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val smartTrips: StateFlow<List<SmartTrip>> = repository.allSmartTrips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val surpriseTrips: StateFlow<List<SurpriseTrip>> = repository.allSurpriseTrips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gifts: StateFlow<List<Gift>> = repository.allGifts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Temporary UI Loading and Result States ---
    private val _isGeneratingTrip = MutableStateFlow(false)
    val isGeneratingTrip: StateFlow<Boolean> = _isGeneratingTrip.asStateFlow()

    private val _generatedTripResult = MutableStateFlow<SmartTripPlanResult?>(null)
    val generatedTripResult: StateFlow<SmartTripPlanResult?> = _generatedTripResult.asStateFlow()

    private val _isGeneratingSurprise = MutableStateFlow(false)
    val isGeneratingSurprise: StateFlow<Boolean> = _isGeneratingSurprise.asStateFlow()

    private val _generatedSurpriseResult = MutableStateFlow<SurpriseTripPlanResult?>(null)
    val generatedSurpriseResult: StateFlow<SurpriseTripPlanResult?> = _generatedSurpriseResult.asStateFlow()

    // --- Actions ---

    fun createExperience(
        title: String,
        host: String,
        hostRole: String,
        description: String,
        location: String,
        price: Double,
        category: String,
        duration: String,
        imageResName: String
    ) {
        viewModelScope.launch {
            repository.insertExperience(
                LocalExperience(
                    title = title,
                    host = host,
                    hostRole = hostRole,
                    description = description,
                    location = location,
                    price = price,
                    category = category,
                    duration = duration,
                    imageResName = imageResName,
                    isCustom = true
                )
            )
        }
    }

    fun bookExperience(
        experienceId: Int,
        experienceTitle: String,
        host: String,
        bookingDate: Long,
        numberOfPeople: Int,
        totalPrice: Double
    ) {
        viewModelScope.launch {
            repository.insertBooking(
                BookedExperience(
                    experienceId = experienceId,
                    experienceTitle = experienceTitle,
                    host = host,
                    bookingDate = bookingDate,
                    numberOfPeople = numberOfPeople,
                    totalPrice = totalPrice,
                    status = "مؤكد"
                )
            )
        }
    }

    fun generateAndSaveSmartTrip(
        budget: Double,
        peopleCount: Int,
        durationDays: Int,
        tripType: String,
        preferredActivities: String = "",
        accommodationType: String = "",
        dietaryRestrictions: String = "",
        physicalLevel: String = ""
    ) {
        viewModelScope.launch {
            _isGeneratingTrip.value = true
            _generatedTripResult.value = null
            try {
                val result = repository.generateSmartTripPlan(
                    budget = budget,
                    peopleCount = peopleCount,
                    durationDays = durationDays,
                    tripType = tripType,
                    preferredActivities = preferredActivities,
                    accommodationType = accommodationType,
                    dietaryRestrictions = dietaryRestrictions,
                    physicalLevel = physicalLevel
                )
                _generatedTripResult.value = result

                // Save to Room DB automatically
                repository.insertSmartTrip(
                    SmartTrip(
                        budget = budget,
                        peopleCount = peopleCount,
                        durationDays = durationDays,
                        tripType = tripType,
                        suggestedCity = result.suggestedCity,
                        hotelName = result.hotelName,
                        fullItineraryJson = result.fullItinerary,
                        totalCostEstimate = result.totalCostEstimate,
                        preferredActivities = preferredActivities,
                        accommodationType = accommodationType,
                        dietaryRestrictions = dietaryRestrictions,
                        physicalLevel = physicalLevel
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isGeneratingTrip.value = false
            }
        }
    }

    fun generateAndSaveSurpriseTrip(
        budget: Double,
        durationDays: Int,
        interests: String
    ) {
        viewModelScope.launch {
            _isGeneratingSurprise.value = true
            _generatedSurpriseResult.value = null
            try {
                val result = repository.generateSurpriseTripPlan(
                    budget = budget,
                    durationDays = durationDays,
                    interests = interests
                )
                _generatedSurpriseResult.value = result

                // Save as locked surprise trip
                repository.insertSurpriseTrip(
                    SurpriseTrip(
                        budget = budget,
                        durationDays = durationDays,
                        interests = interests,
                        cityName = result.cityName,
                        hotelName = result.hotelName,
                        itinerary = result.itinerary,
                        isLocked = true
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isGeneratingSurprise.value = false
            }
        }
    }

    fun unlockSurpriseTrip(id: Int) {
        viewModelScope.launch {
            repository.unlockSurpriseTrip(id)
        }
    }

    fun sendGift(
        recipientName: String,
        recipientPhone: String,
        giftType: String,
        giftTitle: String,
        message: String
    ) {
        viewModelScope.launch {
            repository.insertGift(
                Gift(
                    recipientName = recipientName,
                    recipientPhone = recipientPhone,
                    giftType = giftType,
                    giftTitle = giftTitle,
                    message = message
                )
            )
        }
    }

    fun clearGeneratedStates() {
        _generatedTripResult.value = null
        _generatedSurpriseResult.value = null
    }
}

class AppViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

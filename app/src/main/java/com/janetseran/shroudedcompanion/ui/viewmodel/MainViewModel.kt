package com.janetseran.shroudedcompanion.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import android.content.Intent
import androidx.lifecycle.viewModelScope
import com.janetseran.shroudedcompanion.data.cloud.CloudSaveMetadata
import com.janetseran.shroudedcompanion.data.cloud.DriveCloudSaveManager
import com.janetseran.shroudedcompanion.data.cloud.GoogleAccountUser
import com.janetseran.shroudedcompanion.data.cloud.GoogleAuthManager
import com.janetseran.shroudedcompanion.data.model.AppThemeMode
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.CharacterBackground
import com.janetseran.shroudedcompanion.data.model.CharacterMoney
import com.janetseran.shroudedcompanion.data.model.CharacterProfile
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.EncounterProfile
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.repository.CharacterRepository
import com.janetseran.shroudedcompanion.data.repository.EncounterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen(val title: String) {
    CHARACTERS("Characters"),
    CREATE_CHARACTER("New Character"),
    CHARACTER_DETAIL("Character Details"),
    EXPORT("Export"),
    GM_TOOLS("GM Tools"),
    SETTINGS("Settings")
}

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.CHARACTERS,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM_DEFAULT,
    val characters: List<CharacterProfile> = emptyList(),
    val selectedCharacter: CharacterProfile? = null,
    val gmInventory: List<InventoryItem> = emptyList(),
    val gmMagicObjects: List<MagicObject> = emptyList(),
    val gmCraftingProjects: List<CraftingProject> = emptyList(),
    val encounters: List<EncounterProfile> = emptyList(),
    val isImportMode: Boolean = false,
    val googleUser: GoogleAccountUser? = null,
    val isSyncingCloud: Boolean = false,
    val cloudSyncMessage: String? = null,
    val cloudSaveMetadata: CloudSaveMetadata? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CharacterRepository(application)
    private val encounterRepository = EncounterRepository(application)
    val googleAuthManager = GoogleAuthManager(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
        checkGoogleAccountState()
    }

    private fun checkGoogleAccountState() {
        val user = googleAuthManager.getLastSignedInAccount()
        _uiState.update { it.copy(googleUser = user) }
        if (user != null) {
            refreshCloudSaveMetadata(user)
        }
    }

    fun onGoogleSignInResult(data: Intent?) {
        val result = googleAuthManager.handleSignInResult(data)
        result.onSuccess { user ->
            _uiState.update {
                it.copy(
                    googleUser = user,
                    cloudSyncMessage = "Signed in as ${user.email}"
                )
            }
            refreshCloudSaveMetadata(user)
        }.onFailure { error ->
            _uiState.update {
                it.copy(cloudSyncMessage = "Google Sign-In failed: ${error.localizedMessage}")
            }
        }
    }

    fun signOutGoogle() {
        googleAuthManager.signOut {
            _uiState.update {
                it.copy(
                    googleUser = null,
                    cloudSaveMetadata = null,
                    cloudSyncMessage = "Signed out of Google account"
                )
            }
        }
    }

    fun refreshCloudSaveMetadata(user: GoogleAccountUser? = _uiState.value.googleUser) {
        if (user == null) return
        viewModelScope.launch {
            val driveManager = DriveCloudSaveManager(getApplication(), user.account)
            val result = driveManager.getCloudSaveMetadata()
            result.onSuccess { meta ->
                _uiState.update { it.copy(cloudSaveMetadata = meta) }
            }
        }
    }

    fun uploadToCloud() {
        val user = _uiState.value.googleUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCloud = true, cloudSyncMessage = null) }
            val jsonData = repository.exportAllDataAsJson()
            val driveManager = DriveCloudSaveManager(getApplication(), user.account)
            val result = driveManager.uploadCloudSave(jsonData)

            result.onSuccess {
                refreshCloudSaveMetadata(user)
                _uiState.update {
                    it.copy(
                        isSyncingCloud = false,
                        cloudSyncMessage = "Cloud save uploaded successfully!"
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSyncingCloud = false,
                        cloudSyncMessage = "Upload failed: ${error.localizedMessage}"
                    )
                }
            }
        }
    }

    fun downloadFromCloud() {
        val user = _uiState.value.googleUser ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCloud = true, cloudSyncMessage = null) }
            val driveManager = DriveCloudSaveManager(getApplication(), user.account)
            val result = driveManager.downloadCloudSave()

            result.onSuccess { jsonData ->
                val success = repository.importAllDataFromJson(jsonData)
                if (success) {
                    loadInitialData()
                    _uiState.update {
                        it.copy(
                            isSyncingCloud = false,
                            cloudSyncMessage = "Save data restored from cloud successfully!"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSyncingCloud = false,
                            cloudSyncMessage = "Failed to parse cloud save data."
                        )
                    }
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSyncingCloud = false,
                        cloudSyncMessage = "Download failed: ${error.localizedMessage}"
                    )
                }
            }
        }
    }

    fun clearCloudSyncMessage() {
        _uiState.update { it.copy(cloudSyncMessage = null) }
    }

    private fun loadInitialData() {
        val themeMode = repository.getThemeMode()
        val characters = repository.getAllCharacters()
        val lastOpenedId = repository.getLastOpenedCharacterId()
        val gmInv = repository.getGMInventory()
        val gmMagic = repository.getGMMagicObjects()
        val gmProjects = repository.getGMCraftingProjects()
        val encounters = encounterRepository.getAllEncounters()

        var initialCharacter: CharacterProfile? = null
        val initialScreen: AppScreen

        if (characters.isEmpty()) {
            initialScreen = AppScreen.CREATE_CHARACTER
        } else {
            val lastOpened = characters.find { it.id == lastOpenedId }
            if (lastOpened != null) {
                initialCharacter = lastOpened
                initialScreen = AppScreen.CHARACTER_DETAIL
            } else {
                initialCharacter = characters.first()
                initialScreen = AppScreen.CHARACTER_DETAIL
            }
        }

        _uiState.update {
            it.copy(
                themeMode = themeMode,
                characters = characters,
                selectedCharacter = initialCharacter,
                currentScreen = initialScreen,
                gmInventory = gmInv,
                gmMagicObjects = gmMagic,
                gmCraftingProjects = gmProjects,
                encounters = encounters
            )
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update {
            it.copy(
                currentScreen = screen,
                isImportMode = if (screen == AppScreen.CREATE_CHARACTER) it.isImportMode else false
            )
        }
    }

    fun navigateToCreateCharacter(isImportMode: Boolean = false) {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.CREATE_CHARACTER,
                isImportMode = isImportMode
            )
        }
    }

    fun openCharacter(character: CharacterProfile) {
        val updated = character.copy(lastOpenedAt = System.currentTimeMillis())
        repository.saveCharacter(updated)
        repository.setLastOpenedCharacterId(updated.id)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = updated,
                currentScreen = AppScreen.CHARACTER_DETAIL
            )
        }
    }

    fun createCharacter(
        name: String,
        background: CharacterBackground,
        attributes: CharacterAttributes,
        skills: CharacterSkills,
        money: CharacterMoney = CharacterMoney()
    ) {
        if (name.isBlank()) return
        val finalizedBackground = background.copy(isCreationFinalized = true)

        // Initialize default current values to final base values if not set
        val initialCurrentValues = attributes.currentValues.toMutableMap()
        for (key in com.janetseran.shroudedcompanion.data.model.AttributeKey.entries) {
            if (!initialCurrentValues.containsKey(key)) {
                initialCurrentValues[key] = attributes.getFinalBaseValue(key, finalizedBackground.muscleComposition)
            }
        }

        val finalizedAttributes = attributes.copy(currentValues = initialCurrentValues)

        val newCharacter = CharacterProfile(
            name = name.trim(),
            background = finalizedBackground,
            attributes = finalizedAttributes,
            skills = skills,
            money = money
        )
        repository.saveCharacter(newCharacter)
        repository.setLastOpenedCharacterId(newCharacter.id)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = newCharacter,
                currentScreen = AppScreen.CHARACTER_DETAIL
            )
        }
    }

    fun updateCharacterBackground(characterId: String, newBackground: CharacterBackground) {
        val current = _uiState.value.selectedCharacter ?: repository.getCharacterById(characterId) ?: return
        val existingBg = current.background

        // Safeguard immutable traits if creation was finalized
        val safeBg = if (existingBg.isCreationFinalized) {
            newBackground.copy(
                lightShadowVulnerability = existingBg.lightShadowVulnerability,
                lightShadowMagic = existingBg.lightShadowMagic,
                isCreationFinalized = true
            )
        } else {
            newBackground
        }

        val updated = current.copy(
            background = safeBg,
            lastOpenedAt = System.currentTimeMillis()
        )
        repository.saveCharacter(updated)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = updated
            )
        }
    }

    fun updateCharacterAttributes(characterId: String, newAttributes: CharacterAttributes) {
        val current = _uiState.value.selectedCharacter ?: repository.getCharacterById(characterId) ?: return

        val updated = current.copy(
            attributes = newAttributes,
            lastOpenedAt = System.currentTimeMillis()
        )
        repository.saveCharacter(updated)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = updated
            )
        }
    }

    fun updateCharacterSkills(characterId: String, newSkills: CharacterSkills) {
        val current = _uiState.value.selectedCharacter ?: repository.getCharacterById(characterId) ?: return

        val updated = current.copy(
            skills = newSkills,
            lastOpenedAt = System.currentTimeMillis()
        )
        repository.saveCharacter(updated)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = updated
            )
        }
    }

    fun updateCharacterInventory(characterId: String, newInventory: List<InventoryItem>) {
        val current = _uiState.value.selectedCharacter ?: repository.getCharacterById(characterId) ?: return

        val updated = current.copy(
            inventory = newInventory,
            lastOpenedAt = System.currentTimeMillis()
        )
        repository.saveCharacter(updated)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = updated
            )
        }
    }

    fun updateCharacterCraftingProjects(characterId: String, newProjects: List<CraftingProject>) {
        val current = _uiState.value.selectedCharacter ?: repository.getCharacterById(characterId) ?: return

        val updated = current.copy(
            craftingProjects = newProjects,
            lastOpenedAt = System.currentTimeMillis()
        )
        repository.saveCharacter(updated)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = updated
            )
        }
    }

    fun updateCharacterMagicObjects(characterId: String, newMagicObjects: List<MagicObject>) {
        val current = _uiState.value.selectedCharacter ?: repository.getCharacterById(characterId) ?: return

        val updated = current.copy(
            magicObjects = newMagicObjects,
            lastOpenedAt = System.currentTimeMillis()
        )
        repository.saveCharacter(updated)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = updated
            )
        }
    }

    fun updateCharacterMoney(characterId: String, newMoney: CharacterMoney) {
        val current = _uiState.value.selectedCharacter ?: repository.getCharacterById(characterId) ?: return

        val updated = current.copy(
            money = newMoney,
            lastOpenedAt = System.currentTimeMillis()
        )
        repository.saveCharacter(updated)

        val freshList = repository.getAllCharacters()
        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = updated
            )
        }
    }

    fun deleteCharacter(id: String) {
        repository.deleteCharacter(id)
        val freshList = repository.getAllCharacters()
        val currentSelected = _uiState.value.selectedCharacter

        val newSelected = if (currentSelected?.id == id) {
            freshList.firstOrNull()
        } else {
            currentSelected
        }

        val nextScreen = if (freshList.isEmpty()) {
            AppScreen.CREATE_CHARACTER
        } else if (_uiState.value.currentScreen == AppScreen.CHARACTER_DETAIL && newSelected == null) {
            AppScreen.CHARACTERS
        } else {
            _uiState.value.currentScreen
        }

        _uiState.update {
            it.copy(
                characters = freshList,
                selectedCharacter = newSelected,
                currentScreen = nextScreen
            )
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        repository.setThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun updateGMInventory(newInv: List<InventoryItem>) {
        repository.saveGMInventory(newInv)
        _uiState.update { it.copy(gmInventory = newInv) }
    }

    fun updateGMMagicObjects(newMagic: List<MagicObject>) {
        repository.saveGMMagicObjects(newMagic)
        _uiState.update { it.copy(gmMagicObjects = newMagic) }
    }

    fun createEncounter(encounter: EncounterProfile) {
        encounterRepository.saveEncounter(encounter)
        val updated = encounterRepository.getAllEncounters()
        _uiState.update { it.copy(encounters = updated) }
    }

    fun updateEncounter(encounter: EncounterProfile) {
        encounterRepository.saveEncounter(encounter)
        val updated = encounterRepository.getAllEncounters()
        _uiState.update { it.copy(encounters = updated) }
    }

    fun deleteEncounter(id: String) {
        encounterRepository.deleteEncounter(id)
        val updated = encounterRepository.getAllEncounters()
        _uiState.update { it.copy(encounters = updated) }
    }
}

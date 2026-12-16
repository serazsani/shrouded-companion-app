package com.janetseran.shroudedcompanion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.janetseran.shroudedcompanion.ui.components.AppDrawer
import com.janetseran.shroudedcompanion.ui.screens.CharacterDetailScreen
import com.janetseran.shroudedcompanion.ui.screens.CharactersListScreen
import com.janetseran.shroudedcompanion.ui.screens.CreateCharacterScreen
import com.janetseran.shroudedcompanion.ui.screens.ExportScreen
import com.janetseran.shroudedcompanion.ui.screens.GMToolsScreen
import com.janetseran.shroudedcompanion.ui.screens.SettingsScreen
import com.janetseran.shroudedcompanion.ui.theme.ShroudedCompanionTheme
import com.janetseran.shroudedcompanion.ui.viewmodel.AppScreen
import com.janetseran.shroudedcompanion.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShroudedCompanionApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShroudedCompanionApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.onGoogleSignInResult(result.data)
    }

    ShroudedCompanionTheme(themeMode = uiState.themeMode) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                AppDrawer(
                    currentScreen = uiState.currentScreen,
                    onSelectScreen = { screen ->
                        viewModel.navigateTo(screen)
                    },
                    onCloseDrawer = {
                        scope.launch { drawerState.close() }
                    }
                )
            }
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    val titleText = when (uiState.currentScreen) {
                        AppScreen.CHARACTERS -> "Characters"
                        AppScreen.CREATE_CHARACTER -> if (uiState.isImportMode) "Import Character" else "New Character"
                        AppScreen.CHARACTER_DETAIL -> uiState.selectedCharacter?.name ?: "Character"
                        AppScreen.EXPORT -> "Export"
                        AppScreen.GM_TOOLS -> "GM Tools"
                        AppScreen.SETTINGS -> "Settings"
                    }

                    val showBackButton = uiState.currentScreen == AppScreen.CREATE_CHARACTER && uiState.characters.isNotEmpty()

                    TopAppBar(
                        title = { Text(titleText) },
                        navigationIcon = {
                            if (showBackButton) {
                                IconButton(onClick = { viewModel.navigateTo(AppScreen.CHARACTERS) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            } else {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "Open Menu"
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors()
                    )
                }
            ) { innerPadding ->
                val modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)

                androidx.compose.foundation.layout.Box(modifier = modifier) {
                    when (uiState.currentScreen) {
                        AppScreen.CHARACTERS -> {
                            CharactersListScreen(
                                characters = uiState.characters,
                                selectedCharacterId = uiState.selectedCharacter?.id,
                                onSelectCharacter = { character ->
                                    viewModel.openCharacter(character)
                                },
                                onCreateNewCharacter = {
                                    viewModel.navigateToCreateCharacter(isImportMode = false)
                                },
                                onImportCharacter = {
                                    viewModel.navigateToCreateCharacter(isImportMode = true)
                                },
                                onDeleteCharacter = { characterId ->
                                    viewModel.deleteCharacter(characterId)
                                }
                            )
                        }

                        AppScreen.CREATE_CHARACTER -> {
                            CreateCharacterScreen(
                                canCancel = uiState.characters.isNotEmpty(),
                                isImportMode = uiState.isImportMode,
                                onCreateCharacter = { name, background, attributes, skills, money ->
                                    viewModel.createCharacter(name, background, attributes, skills, money)
                                },
                                onCancel = {
                                    viewModel.navigateTo(AppScreen.CHARACTERS)
                                }
                            )
                        }

                        AppScreen.CHARACTER_DETAIL -> {
                            CharacterDetailScreen(
                                character = uiState.selectedCharacter,
                                onSwitchCharacter = {
                                    viewModel.navigateTo(AppScreen.CHARACTERS)
                                },
                                onUpdateBackground = { newBg ->
                                    uiState.selectedCharacter?.let { char ->
                                        viewModel.updateCharacterBackground(char.id, newBg)
                                    }
                                },
                                onUpdateAttributes = { newAttr ->
                                    uiState.selectedCharacter?.let { char ->
                                        viewModel.updateCharacterAttributes(char.id, newAttr)
                                    }
                                },
                                onUpdateSkills = { newSkills ->
                                    uiState.selectedCharacter?.let { char ->
                                        viewModel.updateCharacterSkills(char.id, newSkills)
                                    }
                                },
                                onUpdateInventory = { newInv ->
                                    uiState.selectedCharacter?.let { char ->
                                        viewModel.updateCharacterInventory(char.id, newInv)
                                    }
                                },
                                onUpdateCraftingProjects = { newProjects ->
                                    uiState.selectedCharacter?.let { char ->
                                        viewModel.updateCharacterCraftingProjects(char.id, newProjects)
                                    }
                                },
                                onUpdateMagicObjects = { newMagicObjects ->
                                    uiState.selectedCharacter?.let { char ->
                                        viewModel.updateCharacterMagicObjects(char.id, newMagicObjects)
                                    }
                                },
                                onUpdateMoney = { newMoney ->
                                    uiState.selectedCharacter?.let { char ->
                                        viewModel.updateCharacterMoney(char.id, newMoney)
                                    }
                                }
                            )
                        }

                        AppScreen.EXPORT -> {
                            ExportScreen(uiState = uiState)
                        }

                        AppScreen.GM_TOOLS -> {
                            GMToolsScreen(
                                gmInventory = uiState.gmInventory,
                                gmMagicObjects = uiState.gmMagicObjects,
                                encounters = uiState.encounters,
                                onUpdateGMInventory = { newInv -> viewModel.updateGMInventory(newInv) },
                                onUpdateGMMagicObjects = { newMagic -> viewModel.updateGMMagicObjects(newMagic) },
                                onCreateEncounter = { newEnc -> viewModel.createEncounter(newEnc) },
                                onUpdateEncounter = { updated -> viewModel.updateEncounter(updated) },
                                onDeleteEncounter = { id -> viewModel.deleteEncounter(id) }
                            )
                        }

                        AppScreen.SETTINGS -> {
                            SettingsScreen(
                                currentThemeMode = uiState.themeMode,
                                onThemeModeSelected = { mode ->
                                    viewModel.updateThemeMode(mode)
                                },
                                googleUser = uiState.googleUser,
                                isSyncingCloud = uiState.isSyncingCloud,
                                cloudSyncMessage = uiState.cloudSyncMessage,
                                cloudSaveMetadata = uiState.cloudSaveMetadata,
                                onSignInClick = {
                                    googleSignInLauncher.launch(viewModel.googleAuthManager.getSignInIntent())
                                },
                                onSignOutClick = {
                                    viewModel.signOutGoogle()
                                },
                                onUploadCloudClick = {
                                    viewModel.uploadToCloud()
                                },
                                onDownloadCloudClick = {
                                    viewModel.downloadFromCloud()
                                },
                                onClearSyncMessage = {
                                    viewModel.clearCloudSyncMessage()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

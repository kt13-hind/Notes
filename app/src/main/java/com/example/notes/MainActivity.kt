package com.example.notes

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notes.ui.theme.Codelab1NotesTheme
import com.example.notes.ui.theme.ShowLess
import com.example.notes.ui.theme.ShowMore


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel =
            NoteViewModelFactory(this.application, this).create(NoteViewModel::class.java)

        setContent {
            val navController = rememberNavController()
            val notesListState by viewModel.getAllNotes().collectAsState(emptyList())

            NavHost(
                navController = navController,
                startDestination = Routes.NOTES_LIST
            ) {

                composable(Routes.NOTES_LIST) {
                    MainScreen(navController, notesListState, viewModel)
                }
                composable(
                    route = Routes.ADD_NOTE + "?id={id}",
                    arguments = listOf(
                        navArgument("id") {
                            type = NavType.IntType
                            defaultValue = -1
                            nullable = false
                        }
                    )) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("id")
                    AddNoteScreen(viewModel, id)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddNoteScreen(
    viewModel: NoteViewModel? = null,
    id: Int? = null
) {
    DisposableEffect(Unit) {
        onDispose {
            Log.d("AddNoteScreen", "onDispose $id")
            if (id != null && id != -1) {
                viewModel?.updateNote(id)
            } else {
                viewModel?.createANote()
            }
        }
    }
    Codelab1NotesTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
        ) { padding ->
            Surface(
                modifier = Modifier.fillMaxSize().padding(padding),
                color = MaterialTheme.colorScheme.inverseOnSurface,
                shape = ShapeDefaults.ExtraSmall,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TextField(
                        value = viewModel?.heading ?: "",
                        onValueChange = { newHeading ->
                            viewModel?.onHeadingChange(newHeading)
                        },
                        placeholder = { Text(
                            "Title",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp
                            )) },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp
                        ),
                    )
                    Spacer(
                        modifier = Modifier.padding(20.dp)
                    )
                    TextField(
                        value = viewModel?.content ?: "",
                        onValueChange = {
                            viewModel?.onContentChange(it)
                        },
                        placeholder = { Text(
                            "Content",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 18.sp
                            )) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(bottom = 20.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp
                        ),

                        )
                }
            }
        }
    }
}

@Composable
fun MyFloatingActionButton(
    imageVector: ImageVector,
    imageDescription: String,
    onClick: () -> Unit
) {
    FloatingActionButton(
        onClick = onClick
    ) {
        Icon(imageVector, imageDescription)
    }
}

@Composable
fun Greeting(heading: String,
             content: String,
             onNoteEditIconClick: () -> Unit,
             onDeleteClick: () -> Unit) {
    // remember is used to guard against recomposition, so the state is not reset
    // this state variable is unique to every note thus it is not included in the ViewModel
    // also the idea is more than one note can be in expanded state
    var expanded by rememberSaveable { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .clickable {
                expanded = !expanded
            }
    ) {
        CardContent(heading, content, expanded, onNoteEditIconClick, onDeleteClick)
    }
}

@Composable
fun CardContent(
    heading: String,
    content: String,
    expanded: Boolean,
    onNoteEditIconClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = ShapeDefaults.ExtraSmall,
        modifier = Modifier.animateContentSize(
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    ) {
        Row(
            modifier = Modifier
                .wrapContentHeight()
                .padding(all = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top

        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = heading,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 16.sp
                    ),
                    maxLines = if (expanded) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp
                    ),
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { if(expanded) onNoteEditIconClick() }
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Default.EditNote else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) {
                        ShowLess
                    } else {
                        ShowMore
                    }
                )
            }
            IconButton(
                onClick = onDeleteClick
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Note"
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MainScreen(
        notesListState = listOf(
            Note(
                heading = "Hello1",
                content = "Content1"
            ),
            Note(
                heading = "Hello2",
                content = "Content2"
            ),
            Note(
                heading = "Hello3",
                content = "Content3"
            ),
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController? = null,
    notesListState: List<Note>,
    viewModel: NoteViewModel? = null
) {
    Codelab1NotesTheme {
        if (viewModel?.deleteNote != null) {
            BasicAlertDialog(
                onDismissRequest = {  },
            ) {
                Surface(
                    shape = ShapeDefaults.ExtraSmall,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    tonalElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(50.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Delete Note",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = FontFamily.SansSerif
                            )
                        )
                        Spacer(
                            modifier = Modifier.padding(10.dp)
                        )
                        Text("Are you sure you want to delete this note?",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(
                            modifier = Modifier.padding(10.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            TextButton(onClick = { viewModel.onDetetNote(null) },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                ) {
                                Text("Cancel")
                            }
                            TextButton(onClick = { viewModel.deleteNote() },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                ) {
                                Text("Delete", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Notes",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 18.sp
                            ),
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                // SHOW DROP DOWN
                                viewModel?.isDropDownExpanded(true)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings"
                            )
                        }
                        DropdownMenu(
                            expanded = viewModel?.dropDownExpanded ?: false,
                            onDismissRequest = {
                                viewModel?.isDropDownExpanded(false)
                            }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(ExportTypes.csv)
                                },
                                onClick = {
                                    viewModel?.isDropDownExpanded(false)
                                    viewModel?.onExport(ExportTypes.csv)
                                }

                            )
                            DropdownMenuItem(
                                text = {
                                    Text(ExportTypes.txt)
                                },
                                onClick = {
                                    viewModel?.isDropDownExpanded(false)
                                    viewModel?.onExport(ExportTypes.txt)
                                }

                            )

                        }
                    },
                )
            },
            floatingActionButton = {
                MyFloatingActionButton(
                    Icons.Default.Add,
                    "Add a note icon"
                ) {
                    navController?.navigate(Routes.ADD_NOTE)
                }
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                ) {
                    items(items = notesListState) { item ->
                        Greeting(
                            heading = item.heading,
                            content = item.content,
                            onNoteEditIconClick = {
                                val route = Routes.ADD_NOTE + "?id=${item.id}"
                                navController?.navigate(route)
                                viewModel?.onHeadingChange(item.heading)
                                viewModel?.onContentChange(item.content)
                            }
                        ) {
                            viewModel?.onDetetNote(item)
                        }
                    }
                }
            }
        }
    }
}

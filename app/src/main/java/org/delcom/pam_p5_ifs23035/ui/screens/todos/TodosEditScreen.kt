package org.delcom.pam_p5_ifs23035.ui.screens.todos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_p5_ifs23035.helper.AlertHelper
import org.delcom.pam_p5_ifs23035.helper.AlertState
import org.delcom.pam_p5_ifs23035.helper.AlertType
import org.delcom.pam_p5_ifs23035.helper.ConstHelper
import org.delcom.pam_p5_ifs23035.helper.RouteHelper
import org.delcom.pam_p5_ifs23035.helper.SuspendHelper
import org.delcom.pam_p5_ifs23035.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p5_ifs23035.network.todos.data.ResponseTodoData
import org.delcom.pam_p5_ifs23035.ui.components.BottomNavComponent
import org.delcom.pam_p5_ifs23035.ui.components.LoadingUI
import org.delcom.pam_p5_ifs23035.ui.components.TopAppBarComponent
import org.delcom.pam_p5_ifs23035.ui.viewmodels.AuthUIState
import org.delcom.pam_p5_ifs23035.ui.viewmodels.AuthViewModel
import org.delcom.pam_p5_ifs23035.ui.viewmodels.TodoActionUIState
import org.delcom.pam_p5_ifs23035.ui.viewmodels.TodoUIState
import org.delcom.pam_p5_ifs23035.ui.viewmodels.TodoViewModel

@Composable
fun TodosEditScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    todoViewModel: TodoViewModel,
    todoId: String
) {

    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateTodo by todoViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var todo by remember { mutableStateOf<ResponseTodoData?>(null) }
    var authToken by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {

        isLoading = true

        if(uiStateAuth.auth !is AuthUIState.Success){
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }

        authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken

        uiStateTodo.todo = TodoUIState.Loading
        uiStateTodo.todoChange = TodoActionUIState.Loading

        todoViewModel.getTodoById(authToken!!, todoId)
    }

    LaunchedEffect(uiStateTodo.todo) {

        if (uiStateTodo.todo !is TodoUIState.Loading) {

            if (uiStateTodo.todo is TodoUIState.Success) {

                todo = (uiStateTodo.todo as TodoUIState.Success).data
                isLoading = false

            } else {

                RouteHelper.back(navController)
                isLoading = false
            }
        }
    }

    fun onSave(title: String, description: String, isDone: Boolean, urgency: String) {

        isLoading = true
        todoViewModel.putTodo(authToken!!, todoId, title, description, isDone, urgency)
    }

    LaunchedEffect(uiStateTodo.todoChange) {

        when (val state = uiStateTodo.todoChange) {

            is TodoActionUIState.Success -> {

                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)

                RouteHelper.to(
                    navController,
                    ConstHelper.RouteNames.TodosDetail.path.replace("{todoId}", todoId),
                    true
                )

                isLoading = false
            }

            is TodoActionUIState.Error -> {

                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isLoading = false
            }

            else -> {}
        }
    }

    if (isLoading || todo == null) {

        LoadingUI()
        return
    }

    Scaffold(
        bottomBar = { BottomNavComponent(navController = navController) }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {

            Column(modifier = Modifier.fillMaxWidth()) {

                TopAppBarComponent(
                    navController = navController,
                    title = "MODIFY MISSION",
                    showBackButton = true,
                )

                Box(modifier = Modifier.weight(1f)) {

                    TodosEditUI(
                        todo = todo!!,
                        onSave = ::onSave
                    )
                }
            }
        }
    }
}

@Composable
fun TodosEditUI(
    todo: ResponseTodoData,
    onSave: (String, String, Boolean, String) -> Unit
) {

    val alertState = remember { mutableStateOf(AlertState()) }

    var dataTitle by remember { mutableStateOf(todo.title) }
    var dataDescription by remember { mutableStateOf(todo.description) }
    var dataIsDone by remember { mutableStateOf(todo.isDone) }
    var dataUrgency by remember { mutableStateOf(todo.urgency ?: "Low") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Text(
            text = "MISSION PARAMETERS",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        FuturisticEditField(
            value = dataTitle,
            onValueChange = { dataTitle = it },
            label = "MISSION TITLE"
        )

        Column {

            Text(
                text = "PRIORITY LEVEL",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                listOf("Low","Medium","High").forEach { level ->

                    val color = when(level){

                        "High" -> MaterialTheme.colorScheme.error
                        "Medium" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Surface(

                        onClick = { dataUrgency = level },

                        color =
                            if(dataUrgency == level)
                                color.copy(alpha = 0.2f)
                            else
                                MaterialTheme.colorScheme.surface,

                        shape = RoundedCornerShape(8.dp),

                        border = BorderStroke(
                            1.dp,
                            if(dataUrgency == level)
                                color
                            else
                                MaterialTheme.colorScheme.outline
                        ),

                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ){

                        Box(contentAlignment = Alignment.Center){

                            Text(
                                text = level,
                                style = MaterialTheme.typography.labelMedium,
                                color =
                                    if(dataUrgency == level)
                                        color
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        FuturisticEditField(
            value = dataDescription,
            onValueChange = { dataDescription = it },
            label = "MISSION BRIEFING",
            minLines = 5
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(

            onClick = {

                if(dataTitle.isEmpty()){
                    AlertHelper.show(alertState, AlertType.ERROR, "TITLE REQUIRED")
                    return@Button
                }

                if(dataDescription.isEmpty()){
                    AlertHelper.show(alertState, AlertType.ERROR, "DESCRIPTION REQUIRED")
                    return@Button
                }

                onSave(dataTitle,dataDescription,dataIsDone,dataUrgency)
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),

            shape = RoundedCornerShape(12.dp)
        ){

            Icon(
                Icons.Default.Save,
                null,
                tint = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                "UPDATE MISSION",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if(alertState.value.isVisible){

        AlertDialog(

            onDismissRequest = { AlertHelper.dismiss(alertState) },

            containerColor = MaterialTheme.colorScheme.surface,

            title = {
                Text(
                    alertState.value.type.title,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },

            text = {
                Text(
                    alertState.value.message,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },

            confirmButton = {

                TextButton(
                    onClick = { AlertHelper.dismiss(alertState) }
                ){

                    Text(
                        "OK",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
    }
}

@Composable
fun FuturisticEditField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minLines: Int = 1
) {

    Column {

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(

            value = value,

            onValueChange = onValueChange,

            modifier = Modifier.fillMaxWidth(),

            colors = OutlinedTextFieldDefaults.colors(

                focusedBorderColor = MaterialTheme.colorScheme.primary,

                unfocusedBorderColor = MaterialTheme.colorScheme.outline,

                cursorColor = MaterialTheme.colorScheme.primary,

                focusedContainerColor = MaterialTheme.colorScheme.surface,

                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),

            shape = RoundedCornerShape(12.dp),

            minLines = minLines
        )
    }
}
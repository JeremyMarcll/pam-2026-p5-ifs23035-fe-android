package org.delcom.pam_p5_ifs23035.ui.screens.todos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import org.delcom.pam_p5_ifs23035.ui.viewmodels.TodoViewModel

@Composable
fun TodosAddScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    todoViewModel: TodoViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateTodo by todoViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var tmpTodo by remember { mutableStateOf<ResponseTodoData?>(null) }
    val authToken = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if(uiStateAuth.auth !is AuthUIState.Success){
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        uiStateTodo.todoAdd = TodoActionUIState.Loading
    }

    fun onSave(title: String, description: String, urgency: String) {
        if(authToken.value == null) return
        isLoading = true
        tmpTodo = ResponseTodoData(title = title, description = description, urgency = urgency)
        todoViewModel.postTodo(authToken = authToken.value!!, title = title, description = description, urgency = urgency)
    }

    LaunchedEffect(uiStateTodo.todoAdd) {
        when (val state = uiStateTodo.todoAdd) {
            is TodoActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                RouteHelper.to(navController, ConstHelper.RouteNames.Todos.path, true)
                isLoading = false
            }
            is TodoActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading) {
        LoadingUI()
        return
    }

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary
        )
    )

    Scaffold(
        bottomBar = { BottomNavComponent(navController = navController) }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(gradientBrush).padding(paddingValues)) {
            Column(modifier = Modifier.fillMaxWidth()) {

                TopAppBarComponent(
                    navController = navController,
                    title = "Tambah Todo",
                    showBackButton = true,
                )

                Box(modifier = Modifier.weight(1f)) {
                    TodosAddUI(tmpTodo = tmpTodo, onSave = ::onSave)
                }
            }
        }
    }
}

@Composable
fun TodosAddUI(tmpTodo: ResponseTodoData?, onSave: (String, String, String) -> Unit) {

    val alertState = remember { mutableStateOf(AlertState()) }

    var dataTitle by remember { mutableStateOf(tmpTodo?.title ?: "") }
    var dataDescription by remember { mutableStateOf(tmpTodo?.description ?: "") }
    var dataUrgency by remember { mutableStateOf(tmpTodo?.urgency ?: "Low") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Text(
            text = "Detail Todo",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        AppTextField(
            value = dataTitle,
            onValueChange = { dataTitle = it },
            label = "Judul Todo"
        )

        Column {

            Text(
                text = "Tingkat Prioritas",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                listOf("Low", "Medium", "High").forEach { level ->

                    val color = when(level) {
                        "High" -> MaterialTheme.colorScheme.error
                        "Medium" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
                    }

                    val textColor = when(level) {
                        "High" -> MaterialTheme.colorScheme.onError
                        "Medium" -> MaterialTheme.colorScheme.onSecondary
                        else -> MaterialTheme.colorScheme.onPrimary
                    }

                    Surface(
                        onClick = { dataUrgency = level },
                        color = if (dataUrgency == level)
                            color
                        else
                            MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (dataUrgency == level)
                                color
                            else
                                MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ) {

                        Box(contentAlignment = Alignment.Center) {

                            Text(
                                text = level,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (dataUrgency == level)
                                    textColor
                                else
                                    MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        AppTextField(
            value = dataDescription,
            onValueChange = { dataDescription = it },
            label = "Deskripsi Todo",
            minLines = 5
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {

                if(dataTitle.isEmpty()){
                    AlertHelper.show(alertState, AlertType.ERROR, "Judul harus diisi")
                    return@Button
                }

                if(dataDescription.isEmpty()){
                    AlertHelper.show(alertState, AlertType.ERROR, "Deskripsi harus diisi")
                    return@Button
                }

                onSave(dataTitle, dataDescription, dataUrgency)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {

            Icon(
                Icons.Default.Save,
                null,
                tint = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                "Simpan Todo",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (alertState.value.isVisible) {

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
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { AlertHelper.dismiss(alertState) }
                ) {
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
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minLines: Int = 1
) {

    Column {

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge,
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
package ca.hccis.squash.screens.components


import android.app.DatePickerDialog
import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.widget.DatePicker
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import ca.hccis.squash.ui.form.FormOutlinedTextField
import java.util.Calendar

@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_YES
)
@Preview(
    name = "Light Mode",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_NO
)
@Composable
fun DatePickerFieldPreview() {
    DatePickerField()
}

@Composable
fun DatePickerField(
    label: String = "Date",
    selectedDate: String = "",
    isError: Boolean = false,
    onDateSelected: (String) -> Unit = { _ -> },
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
                var monthString = ""+(month+1)
                if (month < 9){
                    monthString = "0$monthString"
                }
                var dayString = ""+dayOfMonth
                if (dayOfMonth < 10){
                    dayString = "0$dayString"
                }
                val date = "$year-$monthString-$dayString"
                onDateSelected(date)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
        )
    }
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        FormOutlinedTextField(
            value = selectedDate,
            onValueChange = {  },
            label = "$label (YYYY-MM-DD)",
            isError = isError,
            modifier = Modifier.fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        datePickerDialog.show()
                        focusManager.clearFocus()
                    }
                }
        )
    }
}

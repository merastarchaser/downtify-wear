package com.henriquesebastiao.downtify.wear

import android.content.Context
import android.graphics.Color as AndroidColor
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.wear.compose.material.Text

/** Native EditText keeps Wear's full-screen extracted editor and its committed text in the same input connection. */
@Composable
internal fun SearchEntry(vm: WearViewModel) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Surface).padding(14.dp)) {
        Text("Artista, canción o enlace", color = Lime, fontSize = 11.sp)
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(34.dp),
            factory = { context ->
                WearSearchEditText(context).apply {
                    setSingleLine(true)
                    inputType = InputType.TYPE_CLASS_TEXT
                    imeOptions = EditorInfo.IME_ACTION_SEARCH
                    setTextColor(AndroidColor.WHITE)
                    setHintTextColor(AndroidColor.LTGRAY)
                    textSize = 16f
                    hint = "Buscar música"
                    background = null
                    setPadding(0, 0, 0, 0)
                    setSelectAllOnFocus(true)
                    addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                            if (!binding && s.toString() != vm.queryText) vm.search(s.toString())
                        }
                        override fun afterTextChanged(s: Editable?) = Unit
                    })
                    setOnEditorActionListener { _, action, event ->
                        if (action == EditorInfo.IME_ACTION_SEARCH || action == EditorInfo.IME_ACTION_DONE ||
                            event?.keyCode == KeyEvent.KEYCODE_ENTER
                        ) {
                            vm.search(text.toString())
                            clearFocus()
                            context.getSystemService(
                                InputMethodManager::class.java,
                            ).hideSoftInputFromWindow(windowToken, 0)
                            true
                        } else {
                            false
                        }
                    }
                }
            },
            update = { view ->
                if (view.text.toString() != vm.queryText) {
                    view.binding = true
                    view.setText(vm.queryText)
                    view.setSelection(view.text.length)
                    view.binding = false
                }
            },
        )
    }
}

private class WearSearchEditText(context: Context) : EditText(context) {
    var binding = false
}

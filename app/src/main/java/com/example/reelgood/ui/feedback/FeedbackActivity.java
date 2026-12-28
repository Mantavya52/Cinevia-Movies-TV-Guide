package com.example.reelgood.ui.feedback;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.reelgood.R;
import com.example.reelgood.data.local.UserPreferences;
import com.example.reelgood.ui.base.BaseActivity;
import com.example.reelgood.ui.common.ToolbarController;

/**
 * Send Feedback. Name and email start from Settings > Account. For now Submit only confirms
 * with a short message and clears the form (nothing is sent anywhere yet).
 */
public class FeedbackActivity extends BaseActivity {

    private static final float DISABLED_ALPHA = 0.4f;

    private EditText name;
    private EditText email;
    private EditText feedback;
    private TextView helper;
    private TextView submit;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);
        applySystemBarPadding(findViewById(R.id.feedback_root));
        new ToolbarController(findViewById(R.id.feedback_toolbar))
                .setTitle(R.string.feedback_title)
                .setNavigation(R.drawable.ic_close, R.string.action_close, v -> finish());

        name = findViewById(R.id.feedback_name);
        email = findViewById(R.id.feedback_email);
        feedback = findViewById(R.id.feedback_text);
        helper = findViewById(R.id.feedback_helper);
        submit = findViewById(R.id.feedback_submit);

        if (savedInstanceState == null) {
            UserPreferences prefs = UserPreferences.getInstance();
            name.setText(prefs.getFullName());
            email.setText(prefs.getEmail());
        }

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                validate();
            }
        };
        name.addTextChangedListener(watcher);
        email.addTextChangedListener(watcher);
        feedback.addTextChangedListener(watcher);
        submit.setOnClickListener(v -> submit());
        validate();
    }

    /** Submit is dim and the hint says what's missing until every field is filled in. */
    private void validate() {
        boolean complete = !text(name).isEmpty() && !text(email).isEmpty()
                && !text(feedback).isEmpty();
        boolean emailValid = Patterns.EMAIL_ADDRESS.matcher(text(email)).matches();
        boolean valid = complete && emailValid;
        submit.setEnabled(valid);
        submit.setAlpha(valid ? 1f : DISABLED_ALPHA);
        helper.setVisibility(valid ? View.INVISIBLE : View.VISIBLE);
        helper.setText(complete ? R.string.feedback_invalid_email : R.string.feedback_incomplete);
    }

    private void submit() {
        Toast.makeText(this, R.string.feedback_sent, Toast.LENGTH_SHORT).show();
        name.setText(null);
        email.setText(null);
        feedback.setText(null);
        feedback.clearFocus();
        validate();
    }

    private static String text(EditText field) {
        return field.getText().toString().trim();
    }
}

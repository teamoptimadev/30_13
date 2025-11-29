package com.example.a30_13;



import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText editName, editEmail;
    Spinner spinnerSkill;
    Button btnInsert, btnDisplay;
    ListView listParticipants;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        spinnerSkill = findViewById(R.id.spinnerSkill);
        btnInsert = findViewById(R.id.btnInsert);
        btnDisplay = findViewById(R.id.btnDisplay);
        listParticipants = findViewById(R.id.listParticipants);

        db = new DBHelper(this);

        // Skill tracks
        String[] skills = {"Android", "AI", "Cloud", "IoT", "Python", "Web"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, skills);
        spinnerSkill.setAdapter(adapter);

        btnInsert.setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String email = editEmail.getText().toString().trim();
            String skill = spinnerSkill.getSelectedItem().toString();

            if (name.isEmpty()) {
                Toast.makeText(this, "Enter participant name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (email.isEmpty() || !isValidEmail(email)) {
                Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = db.insertParticipant(name, skill, email);
            if (ok) {
                Toast.makeText(this, "Inserted", Toast.LENGTH_SHORT).show();
                editName.setText("");
                editEmail.setText("");
            } else {
                Toast.makeText(this, "Insert failed", Toast.LENGTH_SHORT).show();
            }
        });

        btnDisplay.setOnClickListener(v -> loadParticipants());
    }

    private boolean isValidEmail(CharSequence target) {
        return !TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches();
    }

    private void loadParticipants() {
        Cursor c = db.getParticipantsSortedBySkill();
        ArrayList<String> list = new ArrayList<>();
        String currentSkill = "";
        while (c.moveToNext()) {
            String skill = c.getString(2); // skill column
            String name = c.getString(1);
            String email = c.getString(3);

            // optional grouping heading per skill
            if (!skill.equalsIgnoreCase(currentSkill)) {
                currentSkill = skill;
                list.add("---- " + skill + " ----");
            }

            list.add(name + "  |  " + email);
        }
        c.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        listParticipants.setAdapter(adapter);
    }
}

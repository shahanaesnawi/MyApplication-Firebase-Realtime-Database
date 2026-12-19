package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity5 extends AppCompatActivity {

    private EditText nameInput;
    private EditText messageInput;
    private ListView recordsList;
    private DatabaseReference databaseRef;
    private ArrayList<String> recordsArray;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main5);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseRef = FirebaseDatabase.getInstance().getReference("records");

        nameInput = findViewById(R.id.nameInput);
        messageInput = findViewById(R.id.messageInput);
        recordsList = findViewById(R.id.recordsList);
        Button submitButton = findViewById(R.id.submitButton);
        Button viewButton = findViewById(R.id.viewButton);

        recordsArray = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, recordsArray);
        recordsList.setAdapter(adapter);

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveRecord();
            }
        });

        viewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadRecords();
            }
        });
    }

    private void saveRecord() {
        String name = nameInput.getText().toString().trim();
        String message = messageInput.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(message)) {
            Toast.makeText(MainActivity5.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, String> record = new HashMap<>();
        record.put("name", name);
        record.put("message", message);

        databaseRef.push().setValue(record)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(MainActivity5.this, "Saved successfully", Toast.LENGTH_SHORT).show();
                    nameInput.setText("");
                    messageInput.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity5.this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void loadRecords() {
        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                recordsArray.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    String name = child.child("name").getValue(String.class);
                    String message = child.child("message").getValue(String.class);
                    recordsArray.add(name + " - " + message);
                }

                adapter.notifyDataSetChanged();

                if (recordsArray.isEmpty()) {
                    Toast.makeText(MainActivity5.this, "No records found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity5.this, "Failed to load: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
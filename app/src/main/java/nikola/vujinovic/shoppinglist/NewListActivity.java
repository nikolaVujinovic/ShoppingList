package nikola.vujinovic.shoppinglist;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

public class NewListActivity extends AppCompatActivity {

    DbHelper dbHelper;
    private final String DB_NAME = "shared_list_app.db";

    private HttpHelper httpHelper;
    private static String LISTS_URL = "http://192.168.0.127:3000/lists";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_list);

        TextView naslovText = findViewById(R.id.new_list_text_view);
        EditText naslovEditText = findViewById(R.id.new_list_edit_text);

        RadioGroup radioGroup = findViewById(R.id.radio_group);
        Button saveButton = findViewById(R.id.save_new_list);
        Button okButton = findViewById(R.id.new_list_ok);
        Button homeButton = findViewById(R.id.homeButton);

        String username;
        Intent intent = getIntent();
        username = getIntent().getExtras().getString("username");

        httpHelper = new HttpHelper();
        dbHelper = new DbHelper(NewListActivity.this, DB_NAME, null, 1);


        okButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String naslov = naslovEditText.getText().toString();
                naslovText.setText(naslov);
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*String naslov = naslovText.getText().toString();
                dbHelper = new DbHelper(NewListActivity.this, DB_NAME, null, 1);
                int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                if(selectedRadioButtonId != -1){
                    RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);
                    String selectedText = selectedRadioButton.getText().toString();
                    if(selectedText.equals("Yes")){
                        if (dbHelper.isValidList(naslov)) {
                            Toast.makeText(getApplicationContext(), "Lista vec postoji.", Toast.LENGTH_SHORT).show();
                        } else {
                            Character character = new Character(naslov, username, 1);
                            dbHelper.insertList(character);
                            Intent intent = new Intent(NewListActivity.this, WelcomeActivity.class);
                            intent.putExtra("username", username);
                            startActivity(intent);
                        }
                    }else if(selectedText.equals("No")){
                        if (dbHelper.isValidList(naslov)) {
                            Toast.makeText(getApplicationContext(), "Lista vec postoji.", Toast.LENGTH_SHORT).show();
                        } else {
                            Character character = new Character(naslov, username, 0);
                            dbHelper.insertList(character);
                            Intent intent = new Intent(NewListActivity.this, WelcomeActivity.class);
                            intent.putExtra("username", username);
                            startActivity(intent);
                        }
                    }
                }
                else{
                    Toast.makeText(getApplicationContext(), "Niste popunili potrebno polje.", Toast.LENGTH_SHORT).show();
                }*/
                int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();

                boolean isChecked = radioGroup.getCheckedRadioButtonId() != -1;
                if (!naslovEditText.getText().toString().isEmpty() && naslovEditText.getText().toString().equals(naslovText.getText().toString()) && isChecked) {

                    if (selectedRadioButtonId == R.id.radio_yes) {
                        selectedRadioButtonId = 1;
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    // Create a JSON object with the username and password
                                    JSONObject jsonParams = new JSONObject();
                                    jsonParams.put("name", naslovEditText.getText().toString());
                                    jsonParams.put("creator", username);
                                    jsonParams.put("shared", true);

                                    // Send a POST request to the login endpoint with the JSON object
                                    boolean jsonResponse = httpHelper.postJSONObjectFromURL(LISTS_URL, jsonParams);

                                    // Check if the POST was successful
                                    if (jsonResponse) {
                                        runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                // Display a toast message
                                                Toast.makeText(getApplicationContext(), "List created successfully", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                    }
                                } catch (IOException e) {
                                    e.printStackTrace();
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                        }).start();
                    } else {
                        selectedRadioButtonId = 0;
                    }
                    Character newList = new Character(naslovEditText.getText().toString(), username, selectedRadioButtonId);
                    dbHelper.insertList(newList);
                    Intent intent = new Intent(NewListActivity.this, WelcomeActivity.class);
                    intent.putExtra("username", username);
                    startActivity(intent);
                }
            }
        });

        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(NewListActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}
package nikola.vujinovic.shoppinglist;

import static android.app.PendingIntent.getActivity;

import static java.security.AccessController.getContext;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WelcomeActivity extends AppCompatActivity {

    private ListView list;
    private WelcomeAdapter adapter;

    DbHelper dbHelper;
    private final String DB_NAME = "shared_list_app.db";

    private HttpHelper httpHelper;
    private static String LISTS_URL = "http://192.168.0.127:3000/lists";

    TextView usernameText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        dbHelper = new DbHelper(this, DB_NAME, null, 1);
        httpHelper = new HttpHelper();

        list = findViewById(R.id.lista);
        adapter = new WelcomeAdapter(this);
        list.setAdapter(adapter);

        String username;
        usernameText = findViewById(R.id.welcome_username);
        Intent intent = getIntent();
        username = getIntent().getExtras().getString("username");
        usernameText.setText(username);

        //adapter.addCharacter(new Character("Naslov1", "True"));
        //adapter.addCharacter(new Character("Naslov2", "True"));
        //adapter.addCharacter(new Character("Naslov3", "False"));
        //adapter.addCharacter(new Character("Naslov4", "False"));
        //adapter.addCharacter(new Character("Naslov5", "True"));
        //adapter.addCharacter(new Character("Naslov6", "False"));
        //adapter.addCharacter(new Character("Naslov7", "True"));
        //adapter.addCharacter(new Character("Naslov8", "False"));
        //adapter.addCharacter(new Character("Naslov9", "True"));
        //adapter.addCharacter(new Character("Naslov10", "False"));

        ArrayList<Character> lists = dbHelper.listPersonal(username);
        adapter.update(lists);

        Button newList = findViewById(R.id.new_list);
        Button seeMyLists = findViewById(R.id.see_my_list);
        Button homeButton = findViewById(R.id.homeButton);
        Button seeShared = findViewById(R.id.see_shared);

        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {

                Character clickedItem = (Character) adapter.getItem(i);
                if(clickedItem.getmShare() == 1) {
                    new Thread(new Runnable() {
                        public void run() {
                            try {
                                boolean response = httpHelper.httpDelete(LISTS_URL + "/" + clickedItem.getmCreator() + "/" + clickedItem.getmName());
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (response) {
                                            Toast.makeText(WelcomeActivity.this, "List deleted successfully", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(WelcomeActivity.this, "List not found", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                });
                            } catch (IOException e) {
                                e.printStackTrace();
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    }).start();
                }
                adapter.removeCharacter(clickedItem);
                dbHelper.delete(clickedItem.getmName());
                return true;
            }
        });

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Character character = (Character) adapter.getItem(i);
                String listTitle = character.getmName();
                Intent intent = new Intent(WelcomeActivity.this, ShowListActivity.class);
                intent.putExtra("username", username);
                intent.putExtra("list_title", listTitle);
                intent.putExtra("ischecked", character.getmShare());
                startActivity(intent);
            }
        });

        newList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                AlertDialog.Builder builder = new AlertDialog.Builder(WelcomeActivity.this);
                builder.setTitle("New List Dialog");
                builder.setMessage("Are you sure you want to create new list?");

                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Intent intent = new Intent(WelcomeActivity.this, NewListActivity.class);
                        intent.putExtra("username", username);
                        startActivity(intent);
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });

        seeMyLists.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArrayList<Character> characters = dbHelper.listPersonal(username);
                adapter.update(characters);
            }
        });

        //////////////////////////////////////////////////////////////
        seeShared.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArrayList<Character> lists = new ArrayList<>();
                new Thread(new Runnable() {
                    public void run() {
                        try {
                            JSONArray jsonArray = httpHelper.getJSONArrayFromURL(LISTS_URL);
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject listObject = jsonArray.getJSONObject(i);
                                String creator = listObject.getString("creator");
                                String name = listObject.getString("name");
                                boolean shared = listObject.getBoolean("shared");
                                if (!creator.equals(username)) {
                                        Character character = new Character(name, creator, shared ? 1 : 0);
                                        lists.add(character);

                                }
                            }

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    adapter.update(lists);
                                }
                            });
                        } catch (IOException e) {
                            e.printStackTrace();
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }).start();
            }
        });
        /////////////////////////////////////////////////////////////////////////////////

        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}
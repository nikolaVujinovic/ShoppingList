package nikola.vujinovic.shoppinglist;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.wifi.hotspot2.pps.HomeSp;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

public class ShowListActivity extends AppCompatActivity {

    private Intent intent;
    private ListView list;
    private TaskAdapter adapter;
    DbHelper dbHelper;
    private final String DB_NAME = "shared_list_app.db";

    private HttpHelper httpHelper;
    private static String TASKS_URL = "http://1192.168.0.127:3000/tasks";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_list);

        TextView titleTextView = findViewById(R.id.title_show_list);
        Button addButton = findViewById(R.id.show_list_button);
        Button homeButton = findViewById(R.id.homeButton);
        Button refreshButton = findViewById(R.id.refresh_button);
        EditText titleEditText = findViewById(R.id.show_list_edit_text);
        String title, username;
        int listShared;

        intent = getIntent();
        title = getIntent().getExtras().getString("list_title");
        username = getIntent().getExtras().getString("username");
        listShared = getIntent().getExtras().getInt("ischecked");

        titleTextView.setText(title);

        list = findViewById(R.id.show_list_list);
        adapter = new TaskAdapter(this);
        list.setAdapter(adapter);

        dbHelper = new DbHelper(this, DB_NAME, null, 1);
        ArrayList<Task> itemList = dbHelper.readItems(title);

        adapter.update(itemList);

        httpHelper = new HttpHelper();

        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {
                Task item = (Task) adapter.getItem(i);
                if(listShared == 1) {
                    ArrayList<Task> items = new ArrayList<>();
                    new Thread(new Runnable() {
                        public void run() {
                            try {
                                JSONArray jsonArray = httpHelper.getJSONArrayFromURL(TASKS_URL + "/" + title);
                                for (int i = 0; i < jsonArray.length(); i++) {
                                    JSONObject listObject = jsonArray.getJSONObject(i);
                                    String name = listObject.getString("name");
                                    String id = listObject.getString("_id");
                                    if (item.getmName().equals(name)) {
                                        item.setmID(Integer.valueOf(id));
                                        break;
                                    }
                                }
                                new Thread(new Runnable() {
                                    public void run() {
                                        try {
                                            boolean response = httpHelper.httpDelete(TASKS_URL + "/" + item.getmID());
                                            runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    if (response) {
                                                        Toast.makeText(ShowListActivity.this, "Task deleted successfully", Toast.LENGTH_SHORT).show();
                                                    } else {
                                                        Toast.makeText(ShowListActivity.this, "Task not found", Toast.LENGTH_SHORT).show();
                                                    }
                                                }
                                            });
                                        } catch (IOException e) {
                                            e.printStackTrace();
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    }
                                }).start();
                            } catch (IOException e) {
                                e.printStackTrace();
                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }).start();
                }
                adapter.removeTask(item);
                dbHelper.deleteItem(item.getmID());
                return true;
            }
        });

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String checkNewItem = titleEditText.getText().toString();
                if (!checkNewItem.isEmpty()) {
                    if (!dbHelper.itemExists(checkNewItem)) {
                        Task newTask = new Task(titleEditText.getText().toString(), title, 0);
                        dbHelper.insertItem(newTask);
                        newTask.setmTaskID(dbHelper.itemChangeId(newTask));
                        //adapter.addTask(newTask);
                        titleEditText.setText("");
                        ArrayList<Task> itemsList = dbHelper.readItems(title);
                        adapter.update(itemsList);
                        if (listShared == 1) {
                            new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        // Create a JSON object with the username and password
                                        JSONObject jsonParams = new JSONObject();
                                        jsonParams.put("name", newTask.getmName());
                                        jsonParams.put("list", title);
                                        jsonParams.put("done", (newTask.isTaskChecked() == 1 ? true : false));
                                        jsonParams.put("taskId", Long.toString(newTask.getmTaskID()));

                                        // Send a POST request to the login endpoint with the JSON object
                                        boolean jsonResponse = httpHelper.postJSONObjectFromURL(TASKS_URL, jsonParams);

                                        // Check if the login was successful
                                        if (jsonResponse) {
                                            runOnUiThread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    Toast.makeText(ShowListActivity.this, "Task created successfully", Toast.LENGTH_SHORT).show();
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

                        }
                    }
                }
            }


        });

        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArrayList<Task> items = new ArrayList<>();
                new Thread(new Runnable() {
                    public void run() {
                        try {
                            JSONArray jsonArray = httpHelper.getJSONArrayFromURL(TASKS_URL + "/" + title);
                            if(jsonArray != null) {
                                for (int i = 0; i < jsonArray.length(); i++) {
                                    JSONObject listObject = jsonArray.getJSONObject(i);
                                    String _id = listObject.getString("_id");
                                    String name = listObject.getString("name");
                                    String listt = listObject.getString("list");
                                    boolean done = listObject.getBoolean("done");
                                    Long task = Long.parseLong(listObject.getString("taskId"));

                                    Task item = new Task(name, listt, done ? 1 : 0);
                                    item.setmID(Integer.valueOf(_id));
                                    item.setmTaskID(task);
                                    items.add(item);
                                }
                            }

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    adapter.update(items);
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

        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ShowListActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}
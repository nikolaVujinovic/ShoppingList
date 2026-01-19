package nikola.vujinovic.shoppinglist;

import static android.content.Intent.getIntent;
import static android.content.Intent.getIntentOld;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

public class SyncService extends Service {
   private static final long SYNC_INTERVAL = 30*1000;
   private static final String CHANNEL_ID = "my_channel_id";
   private static final int NOTIFICATION_ID = 1;
   private boolean mRun = true;

   private HttpHelper httpHelper;
   private static String LISTS_URL = "http://192.168.0.127:3000/lists";
    private static String TASKS_URL = "http://1192.168.0.127:3000/tasks";

   private Handler handler;
   private Runnable runnable;
   private DbHelper dbHelper;
   private final String DB_NAME = "shared_list_app.db";

    private String listName;

    public SyncService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        //return super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler();
        dbHelper = new DbHelper(this, DB_NAME,null, 1);
        httpHelper = new HttpHelper();

        new Thread(new Runnable() {
            @Override
            public void run() {
                while (mRun) {
                    try {
                        JSONArray jsonArrayList = httpHelper.getJSONArrayFromURL(LISTS_URL);
                        synchronizeDatabaseList(jsonArrayList);
                        for (int i = 0; i < jsonArrayList.length(); i++) {
                            JSONObject jsonObjectList = jsonArrayList.getJSONObject(i);
                            if (jsonObjectList.getBoolean("shared")) {
                                listName = jsonObjectList.getString("name");
                                JSONArray jsonArrayTask = httpHelper.getJSONArrayFromURL(TASKS_URL + "/" + listName);
                                synchronizeDatabaseTasks(jsonArrayTask);
                            }
                        }
                        sendNotification();
                        Thread.sleep(SYNC_INTERVAL);
                    } catch (IOException e) {
                        e.printStackTrace();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }catch (InterruptedException e){
                        e.printStackTrace();
                    }
                }
            }
        }).start();

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        //handler.removeCallbacks(runnable);
    }

    private void synchronizeDatabaseList(JSONArray jsonArrayList) throws  JSONException {
        if(jsonArrayList == null || jsonArrayList.length() == 0){
            dbHelper.deleteAllLists();
        }else {
            ArrayList<Character> serverDataLists = new ArrayList<>();
            for (int i = 0; i < jsonArrayList.length(); i++) {
                JSONObject jsonObject = jsonArrayList.getJSONObject(i);

                Character listItem = new Character();
                listItem.setmName(jsonObject.getString("name"));
                listItem.setmCreator(jsonObject.getString("creator"));
                listItem.setmShare(jsonObject.getBoolean("shared") ? 1 : 0);
                serverDataLists.add(listItem);
            }

            ArrayList<Character> localDataLists = dbHelper.readLists();
            //dodavanje u lokalnu bazu
            for (Character serverCharacter : serverDataLists) {
                boolean found = false;

                for (Character localCharacter : localDataLists) {
                    if (serverCharacter.getmName().equals(localCharacter.getmName())) {
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    dbHelper.insertList(serverCharacter);
                }
            }
            //brisanje iz lokalne baze
            for (Character localCharacter : localDataLists) {
                boolean found = false;

                for (Character serverCharacter : serverDataLists) {
                    if (serverCharacter.getmName().equals(localCharacter.getmName())) {
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    dbHelper.delete(localCharacter.getmName());
                }
            }
        }
    }

    private void synchronizeDatabaseTasks(JSONArray jsonArrayTasks) throws JSONException{
        if(jsonArrayTasks == null || jsonArrayTasks.length() == 0){
            dbHelper.deleteAllTasks();
        }else {
            ArrayList<Task> serverDataTasks = new ArrayList<>();
            for (int i = 0; i < jsonArrayTasks.length(); i++) {
                JSONObject jsonObjectTask = jsonArrayTasks.getJSONObject(i);
                Task taskItem = new Task();
                taskItem.setmName(jsonObjectTask.getString("name"));
                taskItem.setmList(jsonObjectTask.getString("list"));
                taskItem.setTaskChecked(jsonObjectTask.getBoolean("done") ? 1 : 0);
                taskItem.setmTaskID(jsonObjectTask.getLong("taskId"));
                taskItem.setmID(Integer.valueOf(jsonObjectTask.getString("_id")));
                serverDataTasks.add(taskItem);
            }

            ArrayList<Task> localDataTasks = dbHelper.readAllItems();

            //dodavanje u lokalnu bazu
            for (Task serverTask : serverDataTasks) {
                boolean found = false;
                for (Task localTask : localDataTasks) {
                    if (localTask.getmTaskID() == serverTask.getmTaskID()) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    dbHelper.insertItem(serverTask);
                }
            }

            //brisanje iz lokalne baze
            for (Task localTask : localDataTasks) {
                boolean found = false;

                for (Task serverTask : serverDataTasks) {
                    if (localTask.getmTaskID() == serverTask.getmTaskID()) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    dbHelper.deleteItem(localTask.getmTaskID());
                }
            }
        }

    }


    private void sendNotification() throws SecurityException {
        createNotificationChannel();

        // Kreiranje obaveštenja
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(getString(R.string.notification_message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        // Slanje obaveštenja
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "My Channel";
            String description = "My Channel Description";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
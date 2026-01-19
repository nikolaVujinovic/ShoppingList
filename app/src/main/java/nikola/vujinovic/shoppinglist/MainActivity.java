package nikola.vujinovic.shoppinglist;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Fragment1 fragment1 = new Fragment1();

        getSupportFragmentManager().beginTransaction()
                .add(R.id.fragmentLayout, fragment1)
                .commit();

        Intent serviceIntent = new Intent(MainActivity.this, SyncService.class);
        startService(serviceIntent);


    }
}
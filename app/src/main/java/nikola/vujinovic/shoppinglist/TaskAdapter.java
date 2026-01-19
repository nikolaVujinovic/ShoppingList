package nikola.vujinovic.shoppinglist;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import java.util.ArrayList;

public class TaskAdapter extends BaseAdapter {

    private Context mContext;
    private ArrayList<Task> mTask;

    public TaskAdapter(Context context){
        mContext = context;
        mTask = new ArrayList<Task>();
    }

    @Override
    public int getCount() {
        return mTask.size();
    }

    @Override
    public Object getItem(int i) {
        Object rv = null;
        try{
            rv = mTask.get(i);
        }catch (IndexOutOfBoundsException e){
            e.printStackTrace();
        }
        return rv;
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    public void addTask(Task task){
        mTask.add(task);
        notifyDataSetChanged();
    }

    public void removeTask(Task task){
        mTask.remove(task);
        notifyDataSetChanged();
    }

    public void update(ArrayList<Task> tasks) {
        mTask.clear();
        if(tasks != null) {
            for(Task task : tasks) {
                mTask.add(task);
            }
        }

        notifyDataSetChanged();
    }

    private class ViewHolder{
        TextView textViewTitle;
        CheckBox checkBox;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup viewGroup) {
        ViewHolder vh;
        if(convertView == null){
            LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.task_element, null);
            vh = new ViewHolder();
            vh.textViewTitle = (TextView) convertView.findViewById(R.id.task_title);
            vh.checkBox = (CheckBox) convertView.findViewById(R.id.checkbox);
            convertView.setTag(vh);
        }
        else{
            vh = (ViewHolder) convertView.getTag();
        }
        Task task = (Task) getItem(position);

        vh.textViewTitle.setText(task.getmName());
        vh.checkBox.setChecked(task.isTaskChecked() == 1);

        vh.checkBox.setOnCheckedChangeListener(null);
        vh.checkBox.setTag(position);

        if (task.isTaskChecked() == 1) {
            vh.textViewTitle.setPaintFlags(vh.textViewTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            vh.textViewTitle.setPaintFlags(vh.textViewTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        /*vh.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                int position = (int) buttonView.getTag();
                Task task = (Task) getItem(position);
                task.setChecked(isChecked);

                if (isChecked) {
                    vh.textViewTitle.setPaintFlags(vh.textViewTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                } else {
                    vh.textViewTitle.setPaintFlags(vh.textViewTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                }
            }
        });*/
        vh.checkBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CheckBox checkBox = (CheckBox) v;
                if (checkBox.isChecked()) {
                    vh.textViewTitle.setPaintFlags(vh.textViewTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                    task.setTaskChecked(1);
                } else {
                    vh.textViewTitle.setPaintFlags(vh.textViewTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                    task.setTaskChecked(0);
                }
                //dbHelper.itemUpdate(task);
            }
        });

        return convertView;
    }

}

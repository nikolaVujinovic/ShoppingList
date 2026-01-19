package nikola.vujinovic.shoppinglist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class WelcomeAdapter extends BaseAdapter {
    private Context mContext;
    private ArrayList<Character> mCharacter;

    public WelcomeAdapter(Context context){
        mContext = context;
        mCharacter = new ArrayList<Character>();
    }

    @Override
    public int getCount() {
        return mCharacter.size();
    }

    @Override
    public Object getItem(int i) {
        Object rv = null;
        try{
            rv = mCharacter.get(i);
        }catch (IndexOutOfBoundsException e){
            e.printStackTrace();
        }
        return rv;
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    public void addCharacter(Character character){
        mCharacter.add(character);
        notifyDataSetChanged();
    }
    public void removeCharacter(Character character){
        mCharacter.remove(character);
        notifyDataSetChanged();
    }

    public void update(ArrayList<Character> characters) {
        mCharacter.clear();
        if(characters != null) {
            for(Character character : characters) {
                mCharacter.add(character);
            }
        }

        notifyDataSetChanged();
    }

    private class ViewHolder{
        TextView textViewNaslov;
        TextView textViewShare;
    }

    @Override
    public View getView(int i, View convertView, ViewGroup viewGroup) {
        ViewHolder viewHolder;
        if(convertView == null){
            LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.welcome_list_element, null);
            viewHolder = new ViewHolder();
            viewHolder.textViewNaslov = (TextView) convertView.findViewById(R.id.element_naslov);
            viewHolder.textViewShare = (TextView) convertView.findViewById(R.id.element_share);
            convertView.setTag(viewHolder);
        }
        else{
            viewHolder = (ViewHolder) convertView.getTag();
        }
        Character character = (Character) getItem(i);
        viewHolder.textViewNaslov.setText(character.getmName());
        viewHolder.textViewShare.setText(String.valueOf(character.getmShare()));
        return convertView;
    }
}

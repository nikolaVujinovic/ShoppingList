package nikola.vujinovic.shoppinglist;

public class Task {
    private String mName;
    private int mCheckBox;
    long mTaskID;
    private String mList;
    private int mID;

    public Task(String mName, String mList,  int mCheckBox){
        this.mName = mName;
        this.mList = mList;
        this.mCheckBox = mCheckBox;
    }
    public Task(){}

    public String getmName(){
        return this.mName;
    }

    public void setmName(String mName) {
        this.mName = mName;
    }

    public int isTaskChecked(){
        return mCheckBox;
    }

    public void setTaskChecked(int mCheckBox){
        this.mCheckBox = mCheckBox;
    }

    public int getmID(){
        return this.mID;
    }
    public void setmID(int mID){
        this.mID = mID;
    }

    public void setmList(String mList){
        this.mList = mList;
    }
    public String getmList(){
        return mList;
    }

    public void setmTaskID(long mTaskID){
        this.mTaskID = mTaskID;
    }
    public long getmTaskID(){
        return mTaskID;
    }
}

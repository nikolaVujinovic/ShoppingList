package nikola.vujinovic.shoppinglist;

public class Character {
    private String mName;
    private int mShare;
    private String mCreator;

    public Character() {
    }
    public Character(String mName, String mCreator, int mShare){
        this.mName = mName;
        this.mCreator = mCreator;
        this.mShare = mShare;
    }

    public void setmName(String mName){
        this.mName = mName;
    }
    public String getmName(){
        return this.mName;
    }
    public void setmShare(int mShare){
        this.mShare = mShare;
    }
    public int getmShare(){
        return this.mShare;
    }
    public String getmCreator(){
        return this.mCreator;
   }
    public void setmCreator(String mCreator) {
        this.mCreator = mCreator;
    }
}

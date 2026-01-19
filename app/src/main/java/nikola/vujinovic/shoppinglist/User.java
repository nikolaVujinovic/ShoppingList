package nikola.vujinovic.shoppinglist;

public class User {
    private String mUsername;
    private String mEmail;
    private String mPassword;

    User(String mUsername, String mEmail, String mPassword){
        this.mUsername = mUsername;
        this.mEmail = mEmail;
        this.mPassword = mPassword;
    }
    public String getmEmail() {
        return mEmail;
    }

    public String getmUsername() {
        return mUsername;
    }

    public String getmPassword() {
        return mPassword;
    }

    public void setmUsername(String mUsername) {
        this.mUsername = mUsername;
    }

    public void setmEmail(String mEmail) {
        this.mEmail = mEmail;
    }

    public void setmPassword(String mPassword) {
        this.mPassword = mPassword;
    }

}

package PayloadBuilder;

import org.json.simple.JSONObject;

public class UserPayload {

    //JSON FORMATA
    public static JSONObject userLoginPayload(String email,String password ){
        JSONObject userLogin = new JSONObject();//create an object
        userLogin.put("email",email); //use this object to put key and value in the userLogin
        userLogin.put("password",password);

        return userLogin;

    }
}

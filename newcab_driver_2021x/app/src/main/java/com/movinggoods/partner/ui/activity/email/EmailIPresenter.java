package com.movinggoods.partner.ui.activity.email;

import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface EmailIPresenter<V extends EmailIView> extends MvpPresenter<V>
{
    void login(HashMap<String, Object> obj);
    //void forgot(HashMap<String, Object> obj);
    void forgotPassword(String mobile);
    void forgotPassword1(String email);
    /**
     * Added by- Ashish on 16-09-2022
     * Issue No- 4CH-E04
     * Reason- driver should get OTP on mobile number
     */
    void checkPhoneExists(String email);
    void loginUsingOTPOnPhone(HashMap<String, Object> obj);
    /**
     * End of code addition
     */
}

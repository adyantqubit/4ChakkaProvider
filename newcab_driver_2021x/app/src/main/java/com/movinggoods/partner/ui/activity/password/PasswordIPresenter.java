package com.movinggoods.partner.ui.activity.password;

import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface PasswordIPresenter<V extends PasswordIView> extends MvpPresenter<V> {

    void login(HashMap<String, Object> obj);
    void forgotPassword(String email);

}

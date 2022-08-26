package com.movinggoods.partner.ui.activity.change_password;

import com.movinggoods.partner.base.MvpView;

public interface ChangePasswordIView extends MvpView {


    void onSuccess(Object object);
    void onError(Throwable e);
}

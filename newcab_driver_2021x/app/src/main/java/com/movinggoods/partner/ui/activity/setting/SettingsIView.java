package com.movinggoods.partner.ui.activity.setting;

import com.movinggoods.partner.base.MvpView;

public interface SettingsIView extends MvpView {

    void onSuccess(Object o);

    void onError(Throwable e);

}

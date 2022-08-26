package com.movinggoods.partner.ui.activity.request_money;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.RequestDataResponse;

public interface RequestMoneyIView extends MvpView {

    void onSuccess(RequestDataResponse response);
    void onSuccess(Object response);
    void onError(Throwable e);

}

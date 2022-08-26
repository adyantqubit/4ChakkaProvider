package com.movinggoods.partner.ui.activity.account;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.AccountResponse;

public interface AccountIView extends MvpView {
    void onAddAccountSuccess(AccountResponse account);
    void onSuccess(Object object);

    void onError(Object e);


    void onWithdrawSuccess(Object msg);
}

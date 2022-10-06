package com.movinggoods.partner.ui.activity.account;
/**
 * Created by Ashish on 02-10-2022
 * Issue No - Chakka-129
 * Reason - Payment gateway integration
 */
import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.AccountResponse;

public interface AccountIView extends MvpView {
    void onAddAccountSuccess(AccountResponse account);
    void onSuccess(Object object);

    void onError(Object e);


    void onWithdrawSuccess(Object msg);
}

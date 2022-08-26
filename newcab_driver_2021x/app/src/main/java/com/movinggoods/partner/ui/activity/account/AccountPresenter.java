package com.movinggoods.partner.ui.activity.account;

import com.movinggoods.partner.base.BasePresenter;
import com.movinggoods.partner.data.network.APIClient;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;


public class AccountPresenter<V extends AccountIView> extends BasePresenter<V> implements AccountIPresenter<V> {


    @Override
    public void addAccount(Map<String, String> params) {
        getCompositeDisposable().add(
                APIClient
                        .getAPIClient()
                        .addAccount(params)
                        .subscribeOn(Schedulers.computation())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(getMvpView()::onAddAccountSuccess, getMvpView()::onError));
    }

    @Override
    public void getAccount() {
        getCompositeDisposable().add(
                APIClient
                        .getAPIClient()
                        .getAccount()
                        .subscribeOn(Schedulers.computation())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(getMvpView()::onSuccess,getMvpView()::onError));

    }

    @Override
    public void withdrawAmount(Map<String, String> params) {
        getCompositeDisposable().add(
        APIClient
                .getAPIClient()
                .withdrawAmount(params)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(getMvpView()::onWithdrawSuccess,getMvpView()::onError));
    }


}

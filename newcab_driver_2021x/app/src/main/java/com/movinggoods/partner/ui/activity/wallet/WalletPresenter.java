package com.movinggoods.partner.ui.activity.wallet;

import com.movinggoods.partner.base.BasePresenter;
import com.movinggoods.partner.data.network.APIClient;

import java.util.HashMap;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class WalletPresenter<V extends WalletIView> extends BasePresenter<V> implements WalletIPresenter<V> {

    @Override
    public void getWalletData() {
        getCompositeDisposable().add(APIClient
                .getAPIClient()
                .getWalletTransactions()
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
    }

    @Override
    public void addMoney(HashMap<String, Object> obj) {
        getCompositeDisposable().add(APIClient
                .getAPIClient()
                .addMoney(obj)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
    }

    public void addMoneyRaz(String amount) {
        getCompositeDisposable().add(APIClient
                .getAPIClient()
                .addRazMoney(amount)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
    }

    @Override
    public void getTrip(HashMap<String, Object> params) {
        getCompositeDisposable().add(APIClient
                .getAPIClient2()
                .getTrip(params)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
    }

//    @Override
//    public void createOrder(HashMap<String, Object> obj) {
//        getCompositeDisposable().add(APIClient
//                .getAPIClient()
//                .createOrder(obj)
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribeOn(Schedulers.io())
//                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
//    }

    /**
     * Added by Ashish on 25-09-2022
     * Issue No - Chakka-92
     * Reason - Payment gateway integration
     */
    public void createCashfreeOrder(String amount) {
        getCompositeDisposable().add(APIClient
                .getAPIClient()
                .createCashfreeOrder(amount)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(getMvpView()::onCreateCashfreeOrderSuccess, getMvpView()::onError));
    }

    public void addMoneyCashfree(String amount) {
        getCompositeDisposable().add(APIClient
                .getAPIClient()
                .addMoneyCashfree(amount)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
    }
    /**
     * End of code addition
     */
}

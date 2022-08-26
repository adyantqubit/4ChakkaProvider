package com.movinggoods.partner.ui.activity.help;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.Help;
import com.movinggoods.partner.data.network.model.TripResponse;

public interface HelpIView extends MvpView {

    void onSuccess(Help object);

    void onError(Throwable e);

    void onSuccess(TripResponse tripResponse);

}

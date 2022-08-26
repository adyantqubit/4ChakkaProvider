package com.movinggoods.partner.ui.bottomsheetdialog.rating;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.Rating;

public interface RatingDialogIView extends MvpView {

    void onSuccess(Rating rating);
    void onError(Throwable e);
}

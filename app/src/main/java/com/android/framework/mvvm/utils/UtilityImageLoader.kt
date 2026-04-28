package com.android.framework.mvvm.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.android.framework.mvvm.MyApplication
import com.android.framework.mvvm.R
import com.github.ybq.android.spinkit.SpinKitView
import com.nostra13.universalimageloader.core.DisplayImageOptions
import com.nostra13.universalimageloader.core.ImageLoader
import com.nostra13.universalimageloader.core.assist.FailReason
import com.nostra13.universalimageloader.core.display.CircleBitmapDisplayer
import com.nostra13.universalimageloader.core.listener.SimpleImageLoadingListener

/**
 * Created by Saad on 11/26/2021.
 */
object UtilityImageLoader {
    var mOptions: DisplayImageOptions? = null


    fun showRoundedImageWithNoBackground(mIvImage: ImageView?, url: String?) {
        setRoundedOptionsWithLoader()
        ImageLoader.getInstance()
            .displayImage(url, mIvImage, mOptions, object : SimpleImageLoadingListener() {
                override fun onLoadingFailed(imageUri: String?, view: View?, failReason: FailReason?) {}
                override fun onLoadingStarted(imageUri: String?, view: View?) {}
                override fun onLoadingComplete(imageUri: String?, view: View, loadedImage: Bitmap?) {
                    (view as ImageView).setBackgroundResource(0)
                    view.setBackgroundColor(Color.WHITE)
                    view.setImageBitmap(loadedImage)
                    if (loadedImage == null) {
                        view.setImageResource(R.drawable.user_place_holder)
                    }
                }
            })
    }

    fun showImageWithProgressBar(
        mIvImage: ImageView?,
        url: String?, progressBar: LinearLayout?
    ) {
        setOptionsWithOutLoader()
        ImageLoader.getInstance().displayImage(url, mIvImage, mOptions,
            object : SimpleImageLoadingListener() {
                override fun onLoadingStarted(imageUri: String?, view: View?) {}
                override fun onLoadingComplete(
                    imageUri: String?, view: View,
                    loadedImage: Bitmap?
                ) {
                    (view as ImageView).setBackgroundResource(0)
                    if (progressBar != null) {
                        progressBar.visibility = View.GONE
                    }
                }
            })
    }

    fun showImage(mIvImage: ImageView?, url: String?) {
        setOptionsDrawable()
        ImageLoader.getInstance().displayImage(url, mIvImage, mOptions,
            object : SimpleImageLoadingListener() {
                override fun onLoadingStarted(imageUri: String?, view: View?) {}
                override fun onLoadingComplete(
                    imageUri: String?, view: View,
                    loadedImage: Bitmap?
                ) {
                    (view as ImageView).setBackgroundResource(0)
                }
            })
    }

    fun showImageNew(mIvImage: ImageView?, url: String?) {
        setOptionsWithOutLoader()
        ImageLoader.getInstance().displayImage(url, mIvImage, mOptions,
            object : SimpleImageLoadingListener() {
                override fun onLoadingStarted(imageUri: String?, view: View?) {}
                override fun onLoadingComplete(imageUri: String?, view: View, loadedImage: Bitmap?) {
                    (view as ImageView).setBackgroundResource(0)
                }
            })
    }

    fun showImageRectangle(mIvImage: ImageView?, url: String?) {
        setRectangleOptionsWithOutLoader()
        ImageLoader.getInstance().displayImage(url, mIvImage, mOptions,
            object : SimpleImageLoadingListener() {
                override fun onLoadingStarted(imageUri: String?, view: View?) {}
                override fun onLoadingFailed(imageUri: String?, view: View?, failReason: FailReason?) {
                    super.onLoadingFailed(imageUri, view, failReason)
                }

                override fun onLoadingComplete(
                    imageUri: String?, view: View,
                    loadedImage: Bitmap?
                ) {
                    (view as ImageView).setBackgroundResource(0)
                }
            })
    }

    fun showImageRectangleLoader(
        context: Context?,
        mIvImage: ImageView,
        mIvLoader: SpinKitView,
        url: String?,
        mNoImage: ImageView
    ) {
        setRectangleOptionsWithOutLoader()
        ImageLoader.getInstance()
            .displayImage(url, mIvImage, mOptions, object : SimpleImageLoadingListener() {
                override fun onLoadingStarted(imageUri: String?, view: View?) {}
                override fun onLoadingFailed(imageUri: String?, view: View?, failReason: FailReason?) {
                    super.onLoadingFailed(imageUri, view, failReason)
                    mIvImage.visibility = View.GONE
                    mNoImage.visibility = View.VISIBLE
                    mIvLoader.setVisibility(View.GONE)
                    Toast.makeText(
                        context,
                        "Please connect to internet in order to load image",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onLoadingComplete(
                    imageUri: String?, view: View,
                    loadedImage: Bitmap?
                ) {
                    mIvImage.visibility = View.VISIBLE
                    mNoImage.visibility = View.GONE
                    (view as ImageView).setBackgroundResource(0)
                    mIvLoader.setVisibility(View.GONE)
                }
            })
    }


    private fun setRoundedOptionsWithLoader(): DisplayImageOptions? {
        mOptions = DisplayImageOptions.Builder()
            .cacheInMemory(true)
            .cacheOnDisc(true)
            .showImageForEmptyUri(R.drawable.user_place_holder)
            .showImageOnFail(R.drawable.user_place_holder)
            .showImageOnLoading(R.drawable.image_place)
            .considerExifParams(true)
            .displayer(
                CircleBitmapDisplayer(
                    MyApplication.getInstance()?.getActiveActivity()?.resources
                        ?.getColor(R.color.colorPrimary), 4.0f
                )
            )
            .resetViewBeforeLoading(true).build()
        return mOptions
    }

    private fun setOptionsWithOutLoader(): DisplayImageOptions? {
        mOptions = DisplayImageOptions.Builder().cacheInMemory(true)
            .cacheOnDisc(true)
            .showImageOnLoading(R.drawable.image_place)
            .showImageForEmptyUri(R.drawable.no_image)
            .showImageOnFail(R.drawable.no_image)
            .considerExifParams(true).resetViewBeforeLoading(true).build()
        return mOptions
    }

    private fun setOptionsDrawable(): DisplayImageOptions? {
        mOptions = DisplayImageOptions.Builder()
            .cacheOnDisk(true)
            .cacheInMemory(true)
            .showImageOnLoading(R.drawable.image_place)
            .showImageForEmptyUri(R.drawable.no_image)
            .showImageOnFail(R.drawable.no_image)
            .considerExifParams(true).resetViewBeforeLoading(true).build()
        return mOptions
    }

    private fun setRectangleOptionsWithOutLoader(): DisplayImageOptions? {
        mOptions = DisplayImageOptions.Builder().cacheInMemory(true)
            .cacheOnDisc(true)
            .showImageOnLoading(R.drawable.image_place) //                .displayer(new RoundedBitmapDisplayer(15))
            .showImageForEmptyUri(R.drawable.image_icon)
            .showImageOnFail(R.drawable.image_icon)
            .considerExifParams(true).resetViewBeforeLoading(true).build()
        return mOptions
    }
}
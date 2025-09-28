package com.sample.edgedetection.crop

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import com.sample.edgedetection.EdgeDetectionHandler
import com.sample.edgedetection.base.BaseActivity
import com.sample.edgedetection.view.PaperRectangle

class CropActivity : BaseActivity(), ICropView.Proxy {

    private var showMenuItems = false

    private lateinit var mPresenter: CropPresenter

    private lateinit var initialBundle: Bundle

    override fun prepare() {
        this.initialBundle = intent.getBundleExtra(EdgeDetectionHandler.INITIAL_BUNDLE) as Bundle
        this.title = initialBundle.getString(EdgeDetectionHandler.CROP_TITLE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        findViewById<View>(resId("paper", "id")).post {
            // we have to initialize everything in post when the view has been drawn and we have the actual height and width of the whole view
            mPresenter.onViewsReady(
                findViewById<View>(resId("paper", "id")).width,
                findViewById<View>(resId("paper", "id")).height
            )
        }
    }

    override fun provideContentViewId(): Int = resId("activity_crop", "layout")


    override fun initPresenter() {
        val initialBundle = intent.getBundleExtra(EdgeDetectionHandler.INITIAL_BUNDLE) as Bundle
        mPresenter = CropPresenter(this, initialBundle)
        findViewById<ImageView>(resId("crop", "id")).setOnClickListener {
            Log.e(TAG, "Crop touched!")
            mPresenter.crop()
            changeMenuVisibility(true)
        }
    }

    override fun getPaper(): ImageView = findViewById(resId("paper", "id"))

    override fun getPaperRect() = findViewById<PaperRectangle>(resId("paper_rect", "id"))

    override fun getCroppedPaper() = findViewById<ImageView>(resId("picture_cropped", "id"))

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(resId("crop_activity_menu", "menu"), menu)

        menu.setGroupVisible(resId("enhance_group", "id"), showMenuItems)

        menu.findItem(resId("rotation_image", "id")).isVisible = showMenuItems

        menu.findItem(resId("gray", "id")).title =
            initialBundle.getString(EdgeDetectionHandler.CROP_BLACK_WHITE_TITLE) as String
        menu.findItem(resId("reset", "id")).title =
            initialBundle.getString(EdgeDetectionHandler.CROP_RESET_TITLE) as String

        if (showMenuItems) {
            menu.findItem(resId("action_label", "id")).isVisible = true
            findViewById<ImageView>(resId("crop", "id")).visibility = View.GONE
        } else {
            menu.findItem(resId("action_label", "id")).isVisible = false
            findViewById<ImageView>(resId("crop", "id")).visibility = View.VISIBLE
        }

        return super.onCreateOptionsMenu(menu)
    }


    private fun changeMenuVisibility(showMenuItems: Boolean) {
        this.showMenuItems = showMenuItems
        invalidateOptionsMenu()
    }

    // handle button activities
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                return true
            }
            resId("action_label", "id") -> {
                Log.e(TAG, "Saved touched!")
                item.isEnabled = false
                mPresenter.save()
                setResult(Activity.RESULT_OK)
                System.gc()
                finish()
                return true
            }
            resId("rotation_image", "id") -> {
                Log.e(TAG, "Rotate touched!")
                mPresenter.rotate()
                return true
            }
            resId("gray", "id") -> {
                Log.e(TAG, "Black White touched!")
                mPresenter.enhance()
                return true
            }
            resId("reset", "id") -> {
                Log.e(TAG, "Reset touched!")
                mPresenter.reset()
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
    }

    private fun resId(name: String, defType: String): Int =
        resources.getIdentifier(name, defType, packageName)
}

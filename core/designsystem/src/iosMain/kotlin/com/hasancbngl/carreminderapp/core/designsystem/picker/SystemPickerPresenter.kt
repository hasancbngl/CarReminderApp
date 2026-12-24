package com.hasancbngl.carreminderapp.core.designsystem.picker

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import platform.Foundation.NSSelectorFromString
import platform.UIKit.NSLayoutConstraint
import platform.UIKit.UIAdaptivePresentationControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIBarButtonItem
import platform.UIKit.UIBarButtonSystemItem
import platform.UIKit.UIColor
import platform.UIKit.UIDatePicker
import platform.UIKit.UINavigationController
import platform.UIKit.UIPresentationController
import platform.UIKit.UISheetPresentationControllerDetent
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.navigationItem
import platform.UIKit.presentationController
import platform.UIKit.sheetPresentationController
import platform.UIKit.systemBackgroundColor
import platform.darwin.NSObject

/**
 * Presents a [UIDatePicker] in a native sheet with Cancel / Done, on top of the current screen.
 * Each callback fires at most once; [dismiss] closes the sheet without calling either.
 * The caller must keep a reference while the sheet is up (UIKit holds targets and delegates weakly).
 */
@OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
internal class SystemPickerPresenter(
    private val configure: (UIDatePicker) -> Unit,
    private val onDone: (UIDatePicker) -> Unit,
    private val onCancel: () -> Unit,
) : NSObject(), UIAdaptivePresentationControllerDelegateProtocol {

    private val picker = UIDatePicker()
    private var sheet: UIViewController? = null
    private var finished = false

    fun present() {
        configure(picker)
        val content = UIViewController()
        content.view.backgroundColor = UIColor.systemBackgroundColor
        picker.translatesAutoresizingMaskIntoConstraints = false
        content.view.addSubview(picker)
        val guide = content.view.safeAreaLayoutGuide
        NSLayoutConstraint.activateConstraints(
            listOf(
                picker.topAnchor.constraintEqualToAnchor(guide.topAnchor, constant = 8.0),
                picker.leadingAnchor.constraintEqualToAnchor(guide.leadingAnchor, constant = 16.0),
                picker.trailingAnchor.constraintEqualToAnchor(guide.trailingAnchor, constant = -16.0),
            ),
        )
        content.navigationItem.leftBarButtonItem = UIBarButtonItem(
            barButtonSystemItem = UIBarButtonSystemItem.UIBarButtonSystemItemCancel,
            target = this,
            action = NSSelectorFromString("cancelTapped"),
        )
        content.navigationItem.rightBarButtonItem = UIBarButtonItem(
            barButtonSystemItem = UIBarButtonSystemItem.UIBarButtonSystemItemDone,
            target = this,
            action = NSSelectorFromString("doneTapped"),
        )
        val navigation = UINavigationController(rootViewController = content)
        navigation.sheetPresentationController?.let { controller ->
            controller.detents = listOf(
                UISheetPresentationControllerDetent.mediumDetent(),
                UISheetPresentationControllerDetent.largeDetent(),
            )
            controller.prefersGrabberVisible = true
        }
        navigation.presentationController?.delegate = this
        val host = topViewController()
        if (host == null) {
            finish { onCancel() }
            return
        }
        host.presentViewController(navigation, animated = true, completion = null)
        sheet = navigation
    }

    fun dismiss() {
        finished = true
        sheet?.dismissViewControllerAnimated(true, completion = null)
        sheet = null
    }

    @ObjCAction
    fun doneTapped() = finish { onDone(picker) }

    @ObjCAction
    fun cancelTapped() = finish { onCancel() }

    /** Swipe down on the sheet. */
    override fun presentationControllerDidDismiss(presentationController: UIPresentationController) {
        if (finished) return
        finished = true
        sheet = null
        onCancel()
    }

    private fun finish(callback: () -> Unit) {
        if (finished) return
        finished = true
        sheet?.dismissViewControllerAnimated(true, completion = null)
        sheet = null
        callback()
    }

    private fun topViewController(): UIViewController? {
        val window = UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }
            .firstOrNull { it.isKeyWindow() }
        var top = window?.rootViewController
        while (top?.presentedViewController != null) top = top.presentedViewController
        return top
    }
}

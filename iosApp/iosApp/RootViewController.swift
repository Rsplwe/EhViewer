import Shared
import UIKit

/// Hosts the shared user interface and applies the state of the system bars requested by it.
class RootViewController: UIViewController {
    private let systemUi = MainViewControllerKt.systemUiController
    private let content = MainViewControllerKt.mainViewController()
    private lazy var cover: UIView = {
        let view = UIView()
        view.backgroundColor = .systemBackground
        view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        return view
    }()

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .systemBackground
        systemUi.attach(controller: self) { [weak self] in self?.update() }

        addChild(content)
        content.view.frame = view.bounds
        content.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(content.view)
        content.didMove(toParent: self)

        let center = NotificationCenter.default
        center.addObserver(self, selector: #selector(willResignActive), name: UIApplication.willResignActiveNotification, object: nil)
        center.addObserver(self, selector: #selector(didBecomeActive), name: UIApplication.didBecomeActiveNotification, object: nil)
    }

    private func update() {
        DispatchQueue.main.async { [self] in
            setNeedsStatusBarAppearanceUpdate()
            setNeedsUpdateOfHomeIndicatorAutoHidden()
            setNeedsUpdateOfSupportedInterfaceOrientations()
        }
    }

    @objc private func willResignActive() {
        guard systemUi.hideContentWhenInactive else { return }
        cover.frame = view.bounds
        view.addSubview(cover)
    }

    @objc private func didBecomeActive() {
        cover.removeFromSuperview()
    }

    override var prefersStatusBarHidden: Bool { !systemUi.isStatusBarVisible }

    override var preferredStatusBarStyle: UIStatusBarStyle { systemUi.statusBarDarkContentEnabled ? .darkContent : .lightContent }

    override var prefersHomeIndicatorAutoHidden: Bool { !systemUi.isNavigationBarVisible }

    override var supportedInterfaceOrientations: UIInterfaceOrientationMask {
        UIInterfaceOrientationMask(rawValue: UInt(systemUi.supportedOrientations))
    }
}

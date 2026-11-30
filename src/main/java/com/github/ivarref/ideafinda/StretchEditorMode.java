package com.github.ivarref.ideafinda;

import com.intellij.ide.IdeEventQueue;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.WindowManager;
import org.jetbrains.annotations.NotNull;

import java.awt.event.KeyEvent;

public class StretchEditorMode extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        final Project project = e.getProject();
        final Disposable session = Disposer.newDisposable("StretchEditorMode");

        IdeEventQueue.getInstance().addDispatcher(event -> {
            if (!(event instanceof KeyEvent ke)) {
                return false;                 // let mouse/focus/etc. through
            }

            if (ke.getID() == KeyEvent.KEY_PRESSED) {
                switch (ke.getKeyCode()) {
                    case KeyEvent.VK_ENTER -> {
                        Disposer.dispose(session);      // stop capturing
                        status(project, "");
                    }
                    case KeyEvent.VK_ESCAPE -> {
                        Disposer.dispose(session);      // cancel
                        status(project, "");
                    }
                    default -> { /* non-char keys (arrows, F-keys...) could be handled here */ }
                }
            } else if (ke.getID() == KeyEvent.KEY_TYPED) {
                switch (ke.getKeyChar()) {
                    case 'h' -> {
                        try {
                            Utils.executeActionId("StretchSplitToLeft", e);
                        } catch (NullPointerException ignored) {
                            Disposer.dispose(session);
                            status(project, "");
                        }
                    }
                    case 'l' -> {
                        try {
                            Utils.executeActionId("StretchSplitToRight", e);
                        } catch (NullPointerException ignored) {
                            Disposer.dispose(session);
                            status(project, "");
                        }
                    }
                    default -> {
                    }
                }
            }
            return true;   // consume ALL key events (PRESSED/TYPED/RELEASED) while active
        }, session);

        status(project, "Resize editor using h (stretch left) or l (stretch right)… Enter or Esc to finish");
    }

//    public final @NotNull ActionUpdateThread getActionUpdateThread() {
//        return ActionUpdateThread.EDT;
//    }

    private static void status(Project project, String msg) {
        if (project == null) return;
        StatusBar sb = WindowManager.getInstance().getStatusBar(project);
        if (sb != null) sb.setInfo(msg);
    }
}

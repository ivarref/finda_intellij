package com.github.ivarref.ideafinda;

import com.intellij.ide.IdeEventQueue;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.fileEditor.ex.FileEditorManagerEx;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowAnchor;
import com.intellij.openapi.wm.ToolWindowManager;
import com.intellij.openapi.wm.ToolWindowType;
import com.intellij.openapi.wm.WindowManager;
import com.intellij.openapi.wm.ex.ToolWindowEx;
import com.intellij.util.ui.JBUI;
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
                            stretch(project, e, true);
                        } catch (NullPointerException ignored) {
                            Disposer.dispose(session);
                            status(project, "");
                        }
                    }
                    case 'l' -> {
                        try {
                            stretch(project, e, false);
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

    /**
     * Moves the editor divider left or right. If the editor is split, stretches the split;
     * otherwise moves the divider of visible tool windows docked to the left/right.
     */
    private static void stretch(Project project, AnActionEvent e, boolean left) {
        if (project == null) return;

        if (FileEditorManagerEx.getInstanceEx(project).getWindows().length > 1) {
            Utils.executeActionId(left ? "StretchSplitToLeft" : "StretchSplitToRight", e);
            return;
        }

        int step = JBUI.scale(20);
        ToolWindowManager twm = ToolWindowManager.getInstance(project);
        for (String id : twm.getToolWindowIds()) {
            ToolWindow tw = twm.getToolWindow(id);
            if (!(tw instanceof ToolWindowEx twe) || !tw.isVisible()) continue;
            ToolWindowType type = tw.getType();
            if (type == ToolWindowType.FLOATING || type == ToolWindowType.WINDOWED) continue;

            ToolWindowAnchor anchor = tw.getAnchor();
            if (anchor == ToolWindowAnchor.LEFT) {
                twe.stretchWidth(left ? -step : step);   // divider moves left -> left tool window shrinks
            } else if (anchor == ToolWindowAnchor.RIGHT) {
                twe.stretchWidth(left ? step : -step);   // divider moves left -> right tool window grows
            }
        }
    }

    private static void status(Project project, String msg) {
        if (project == null) return;
        StatusBar sb = WindowManager.getInstance().getStatusBar(project);
        if (sb != null) sb.setInfo(msg);
    }
}

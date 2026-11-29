package com.github.ivarref.ideafinda;

import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.AnActionResult;
import com.intellij.openapi.actionSystem.ex.AnActionListener;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Keeps the IDs of the most recently performed actions.
 * Registered in plugin.xml under applicationListeners.
 */
public class RecentActionsListener implements AnActionListener {

    private static final int MAX_SIZE = 50;

    private static final Deque<String> recent = new ArrayDeque<>();

    @Override
    public void afterActionPerformed(@NotNull AnAction action, @NotNull AnActionEvent event, @NotNull AnActionResult result) {
        String id = ActionManager.getInstance().getId(action);
        if (id == null) {
            // Unregistered/dynamic actions have no ID
            id = action.getClass().getName();
        }
        synchronized (recent) {
            recent.addFirst(id);
            if (recent.size() > MAX_SIZE) {
                recent.removeLast();
            }
        }
    }

    /**
     * Returns recent action IDs, most recent first.
     */
    public static List<String> getRecentActions() {
        synchronized (recent) {
            return new ArrayList<>(recent);
        }
    }
}

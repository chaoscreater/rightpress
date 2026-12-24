package io.github.doctor_clawler.rightpress;

import android.view.KeyEvent;

/** An immutable shortcut. Store validation rejects unsupported or conflicting rules. */
public final class ShortcutRule {
    public final String id;
    public final int keyCode;
    public final int modifiers;
    public final String actionId;
    public final String packageName;
    public final boolean enabled;
    /** Another app's shortcut, in {@link AppShortcut} form; null for every other action. */
    public final String shortcutUri;
    public final String shortcutName;

    public ShortcutRule(String id, int keyCode, int modifiers, String actionId,
                        String packageName, boolean enabled) {
        this(id, keyCode, modifiers, actionId, packageName, enabled, null, null);
    }

    public ShortcutRule(String id, int keyCode, int modifiers, String actionId,
                        String packageName, boolean enabled, String shortcutUri, String shortcutName) {
        this.id = id;
        this.keyCode = keyCode;
        this.modifiers = KeyEvent.normalizeMetaState(modifiers) & ShortcutStore.MODIFIER_MASK;
        this.actionId = actionId;
        this.packageName = packageName;
        this.enabled = enabled;
        this.shortcutUri = shortcutUri;
        this.shortcutName = shortcutName;
    }

    ShortcutRule withEnabled(boolean value) {
        return new ShortcutRule(id, keyCode, modifiers, actionId, packageName, value, shortcutUri, shortcutName);
    }

    /** What the action opens: a package, a saved app shortcut, or nothing. */
    String target() {
        return ActionCatalog.LAUNCH_SHORTCUT.equals(actionId) ? shortcutUri : packageName;
    }
}

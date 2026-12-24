package io.github.doctor_clawler.rightpress;

import android.content.Intent;

import java.net.URISyntaxException;

/**
 * A shortcut another app returned from ACTION_CREATE_SHORTCUT, such as a MacroDroid macro.
 * It is kept as an intent URI, the form home screens use to store the same shortcuts.
 */
final class AppShortcut {
    static final int MAX_URI_LENGTH = 8192, MAX_NAME_LENGTH = 100;
    private static final int GRANT_FLAGS = Intent.FLAG_GRANT_READ_URI_PERMISSION
            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION;
    final String uri;
    final String name;

    private AppShortcut(String uri, String name) { this.uri = uri; this.name = name; }

    /** Returns null when the app gave no shortcut that can be saved and launched later. */
    @SuppressWarnings("deprecation") // Still the only shortcut result a non-launcher app can use.
    static AppShortcut fromResult(Intent result, String fallbackName) {
        if (result == null) return null;
        try {
            Intent launch = result.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT, Intent.class);
            if (launch == null) return null;
            launch = new Intent(launch);
            // The other app must not borrow RightPress's access to any content.
            launch.removeFlags(GRANT_FLAGS);
            String uri = launch.toUri(Intent.URI_INTENT_SCHEME);
            if (parse(uri) == null) return null;
            String name = result.getStringExtra(Intent.EXTRA_SHORTCUT_NAME);
            if (name == null || name.isBlank()) name = fallbackName;
            name = name.trim();
            return new AppShortcut(uri, name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name);
        } catch (RuntimeException unreadable) {
            // The result crosses from another app and may hold classes RightPress cannot load.
            return null;
        }
    }

    /** Returns null for anything that is not a saved shortcut with a real destination. */
    static Intent parse(String uri) {
        if (uri == null || uri.length() > MAX_URI_LENGTH || !uri.startsWith("intent:")) return null;
        try {
            Intent launch = Intent.parseUri(uri, Intent.URI_INTENT_SCHEME);
            launch.removeFlags(GRANT_FLAGS);
            // An empty intent parses as a bare VIEW and would only open a pointless chooser.
            boolean hasTarget = launch.getComponent() != null || launch.getPackage() != null
                    || launch.getData() != null || !Intent.ACTION_VIEW.equals(launch.getAction());
            return hasTarget ? launch : null;
        } catch (URISyntaxException | RuntimeException malformed) {
            return null;
        }
    }
}

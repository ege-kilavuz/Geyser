/*
 * Copyright (c) 2019-2026 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package org.geysermc.geyser.api.util;

/**
 * Controls whether already connected Bedrock sessions are updated when custom content is refreshed.
 */
public enum CustomContentUpdatePolicy {
    /**
     * Publish the refreshed generation for new and reconnecting sessions only. Existing sessions keep
     * the generation they captured at login and are not touched by the refresh. Callers can still
     * update individual connections with
     * {@link org.geysermc.geyser.api.GeyserApi#updateCustomContent(org.geysermc.geyser.api.connection.GeyserConnection)}
     * and check which connections need a reconnect with
     * {@link org.geysermc.geyser.api.GeyserApi#customContentStale(org.geysermc.geyser.api.connection.GeyserConnection)}.
     */
    NEW_SESSIONS_ONLY,
    /**
     * Publish the refreshed generation and update connected sessions where it is safe to do so:
     * sessions whose client-visible mappings, tags, entity identifiers and entity properties for their
     * Bedrock protocol are compatible switch to the published generation on their event loop. If only
     * the resource pack changed, the new pack is offered to the client mid-session so it can download
     * and apply it without reconnecting. Sessions whose mappings or entity data changed keep their
     * pinned generation and are reported as stale.
     */
    UPDATE_COMPATIBLE_SESSIONS
}

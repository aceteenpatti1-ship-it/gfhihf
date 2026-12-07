package com.example.browser

object TelegramAutomationScript {

    fun buildInstallScript(initialStateJson: String): String {
        val escapedJson = initialStateJson
            .replace("\\", "\\\\")
            .replace("'", "\\'")
            .replace("\n", "\\n")
            .replace("\r", "")

        return """
            (function() {
              try {
                if (typeof window.__tgRunToken !== 'number') {
                  window.__tgRunToken = 0;
                }
                if (typeof window.__tgActiveToken !== 'number') {
                  window.__tgActiveToken = 0;
                }
                if (typeof window.__tgBusy !== 'boolean') {
                  window.__tgBusy = false;
                }
                if (typeof window.__tgLastCycleId !== 'number') {
                  window.__tgLastCycleId = -1;
                }

                if (typeof window.__tgLastXCycleId !== 'number') {
                  window.__tgLastXCycleId = -1;
                }
                if (typeof window.__tgLastXRetryNonce !== 'number') {
                  window.__tgLastXRetryNonce = -1;
                }
                if (typeof window.__tgLastXPhase !== 'string') {
                  window.__tgLastXPhase = '';
                }

                window.__tgSyncBridgeState = function(rawJson) {
                  try {
                    const parsed = typeof rawJson === 'string' ? JSON.parse(rawJson) : rawJson;
                    window.__tgBridgeState = parsed || { autoEnabled: false, phase: 'IDLE', cycleId: 0, xAutoEnabled: false, xPhase: 'IDLE', xCycleId: 0 };
                    window.__tgAutoEnabled = !!window.__tgBridgeState.autoEnabled;
                    window.__tgXAutoEnabled = !!window.__tgBridgeState.xAutoEnabled;
                    if (!window.__tgAutoEnabled && !window.__tgXAutoEnabled) {
                      window.__tgRunToken++;
                      window.__tgBusy = false;
                    } else if (window.__tgAutoEnabled) {
                      const cid = typeof window.__tgBridgeState.cycleId === 'number' ? window.__tgBridgeState.cycleId : 0;
                      if (window.__tgBridgeState.phase === 'RUNNING_TASKL1' && cid !== window.__tgLastCycleId) {
                        window.__tgRunToken++;
                        window.__tgBusy = false;
                      }
                      if (typeof window.__tgCheckAndDispatch === 'function') {
                        window.__tgCheckAndDispatch();
                      }
                    } else if (window.__tgXAutoEnabled) {
                      const xCid = typeof window.__tgBridgeState.xCycleId === 'number' ? window.__tgBridgeState.xCycleId : 0;
                      const xRetry = typeof window.__tgBridgeState.x2faOtpRetryNonce === 'number' ? window.__tgBridgeState.x2faOtpRetryNonce : 0;
                      const xPh = window.__tgBridgeState.xPhase || 'IDLE';
                      if ((xPh === 'WAIT_MMX_CREDS' && xCid !== window.__tgLastXCycleId) ||
                          (xPh === 'NEED_X_SIGNUP_OTP' && window.__tgLastXPhase !== 'NEED_X_SIGNUP_OTP') ||
                          (xPh === 'NEED_X_2FA_OTP' && (xRetry !== window.__tgLastXRetryNonce || window.__tgLastXPhase !== 'NEED_X_2FA_OTP')) ||
                          (xPh === 'SEND_MMX_2FA_AND_COOKIES' && window.__tgLastXPhase !== 'SEND_MMX_2FA_AND_COOKIES')) {
                        window.__tgRunToken++;
                        window.__tgBusy = false;
                      }
                      if (typeof window.__tgCheckAndDispatch === 'function') {
                        window.__tgCheckAndDispatch();
                      }
                    }
                  } catch (_) {}
                };

                window.__tgSyncBridgeState('$escapedJson');

                if (window.__tgVaultAutomationInstalled) {
                  return;
                }
                window.__tgVaultAutomationInstalled = true;

                const sleep = ms => new Promise(resolve => setTimeout(resolve, ms));

                function readBridgeState() {
                  try {
                    if (window.AndroidTgBridge && typeof window.AndroidTgBridge.getStateJson === 'function') {
                      const raw = window.AndroidTgBridge.getStateJson();
                      if (raw) {
                        window.__tgBridgeState = JSON.parse(raw);
                        window.__tgAutoEnabled = !!window.__tgBridgeState.autoEnabled;
                        window.__tgXAutoEnabled = !!window.__tgBridgeState.xAutoEnabled;
                      }
                    }
                  } catch (_) {}
                  return window.__tgBridgeState || { autoEnabled: false, phase: 'IDLE', xAutoEnabled: false, xPhase: 'IDLE' };
                }

                function logTg(msg, level) {
                  try {
                    if (window.AndroidTgBridge && typeof window.AndroidTgBridge.logEvent === 'function') {
                      window.AndroidTgBridge.logEvent(String(msg), String(level || 'INFO'));
                    }
                  } catch (_) {}
                }

                function isAutoActive(myToken) {
                  const st = readBridgeState();
                  if (!st.autoEnabled) return false;
                  if (typeof myToken === 'number' && myToken !== window.__tgRunToken) return false;
                  return true;
                }

                function isXAutoActive(myToken) {
                  const st = readBridgeState();
                  if (!st.xAutoEnabled) return false;
                  if (typeof myToken === 'number' && myToken !== window.__tgRunToken) return false;
                  return true;
                }

                function isAnyAutoActive(myToken) {
                  const st = readBridgeState();
                  if (!st.autoEnabled && !st.xAutoEnabled) return false;
                  if (typeof myToken === 'number' && myToken !== window.__tgRunToken) return false;
                  return true;
                }

                const botPeerIdCache = {};

                function getActiveChatContainer() {
                  const vw = window.innerWidth || document.documentElement.clientWidth || 440;
                  const chats = [...document.querySelectorAll('#column-center .chat.active, .chats-container .chat.active, .chat.active')].filter(c => {
                    if (!c.isConnected) return false;
                    const st = getComputedStyle(c);
                    if (st.display === 'none' || st.visibility === 'hidden' || parseFloat(st.opacity) === 0) return false;
                    const r = c.getBoundingClientRect();
                    return r.width > 40 && r.height > 40 && r.right > 20 && r.left < vw - 10;
                  });
                  if (chats.length > 0) return chats[chats.length - 1];
                  const fallback = [...document.querySelectorAll('#column-center .chat, .chats-container .chat')].filter(c => {
                    if (!c.isConnected) return false;
                    const st = getComputedStyle(c);
                    if (st.display === 'none' || st.visibility === 'hidden' || parseFloat(st.opacity) === 0) return false;
                    const r = c.getBoundingClientRect();
                    return r.width > 40 && r.height > 40 && r.right > 20 && r.left < vw - 10;
                  });
                  return fallback.length > 0 ? fallback[fallback.length - 1] : null;
                }

                function isRealTelegramButton(el) {
                  if (!el || !el.isConnected || !el.getClientRects().length) return false;
                  if (el.closest('.is-out')) return false;
                  if (
                    el.closest('.chat-input-control') ||
                    el.classList.contains('chat-input-control-button') ||
                    el.closest('.bot-commands, .btn-menu, .menu-wrapper, .autocomplete-helper, .topbar, .sidebar-left, #column-left')
                  ) {
                    return false;
                  }
                  const activeChat = getActiveChatContainer();
                  const elChat = el.closest('.chat');
                  if (activeChat && elChat && elChat !== activeChat) {
                    return false;
                  }
                  const style = getComputedStyle(el);
                  if (
                    style.display === 'none' ||
                    style.visibility === 'hidden' ||
                    style.pointerEvents === 'none' ||
                    parseFloat(style.opacity) === 0
                  ) {
                    return false;
                  }
                  const rect = el.getBoundingClientRect();
                  if (rect.width <= 0 || rect.height <= 0) return false;
                  if (rect.right <= -4 || rect.left >= (window.innerWidth || 500) + 4) return false;

                  const text = (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim();
                  if (text.startsWith('/')) return false;

                  return !!(
                    el.classList.contains('reply-markup-button') ||
                    el.closest('.reply-markup') ||
                    el.closest('.reply-keyboard') ||
                    el.closest('.InlineButtons') ||
                    el.closest('.ReplyKeyboard')
                  );
                }

                function isRealTelegramButtonF2(el) {
                  if (!el || !el.isConnected || !el.getClientRects().length) return false;
                  if (el.closest('.is-out')) return false;
                  if (el.closest('.sidebar-left, #column-left, .topbar')) return false;
                  const activeChat = getActiveChatContainer();
                  const elChat = el.closest('.chat');
                  if (activeChat && elChat && elChat !== activeChat) return false;
                  return !!(
                    el.classList.contains('reply-markup-button') ||
                    el.closest('.reply-markup') ||
                    el.closest('.reply-keyboard') ||
                    el.tagName.toLowerCase() === 'button'
                  );
                }

                function getChatSnapshotCount() {
                  const scope = getActiveChatContainer() || document;
                  const bubbles = scope.querySelectorAll('.bubble, .message, [data-mid]');
                  const chatContainer = scope.querySelector('.bubbles-inner, .messages-container, .chat-history, [class*="bubbles"]');
                  const chatTextLen = (chatContainer ? chatContainer.innerText : scope.innerText || '').length;
                  return bubbles.length + ':' + chatTextLen;
                }

                function getChatAreaText() {
                  const scope = getActiveChatContainer() || document;
                  const bubbles = [...scope.querySelectorAll('.bubble, .message, [data-mid]')].filter(b => !b.closest('.sidebar-left, #column-left'));
                  if (bubbles.length > 0) {
                    return bubbles.map(b => b.innerText || b.textContent || '').join('\n');
                  }
                  const chatContainer = scope.querySelector('.bubbles-inner, .messages-container, .chat-history, [class*="bubbles"]');
                  return (chatContainer ? chatContainer.innerText : scope.innerText) || '';
                }

                function extractSixDigitCodesFromText(text) {
                  if (!text) return [];
                  const reOtp = /(?:^|[^0-9])([0-9]{6})(?=$|[^0-9])/g;
                  return [...text.matchAll(reOtp)].map(m => m[1].trim());
                }

                function getButtonTextWithEmoji(el) {
                  if (!el) return '';
                  let out = '';
                  const walk = (node) => {
                    if (!node) return;
                    if (node.nodeType === 3) {
                      out += node.nodeValue || '';
                    } else if (node.nodeType === 1) {
                      if (node.tagName === 'IMG') {
                        const alt = node.getAttribute('alt') || node.getAttribute('aria-label') || '';
                        if (alt) out += alt;
                      } else {
                        const children = node.childNodes;
                        for (let i = 0; i < children.length; i++) walk(children[i]);
                      }
                    }
                  };
                  walk(el);
                  return (out || el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim();
                }

                async function waitForMessageDelivery(timeoutMs, myToken) {
                  const startTime = Date.now();
                  while (Date.now() - startTime < timeoutMs) {
                    if (!isAnyAutoActive(myToken)) return false;
                    const scope = getActiveChatContainer() || document;
                    const outBubbles = scope.querySelectorAll('.bubble.is-out, .message.is-out, [class*="is-out"]');
                    if (outBubbles.length > 0) {
                      const latestBubble = outBubbles[outBubbles.length - 1];
                      const text = latestBubble.innerText || latestBubble.textContent || '';
                      if (text.includes('/start') || text.includes('ZCWW') || text.length < 4096) {
                        const hasClock = latestBubble.querySelector('.icon-message-clock, [class*="clock"], [class*="pending"]');
                        const hasCheck = latestBubble.querySelector('.icon-message-check, [class*="check"], [class*="status"]');
                        if (hasCheck || !hasClock) {
                          await sleep(250);
                          return true;
                        }
                      }
                    }
                    await sleep(250);
                  }
                  return true;
                }

                function getActiveIncomingBubbles() {
                  const scope = getActiveChatContainer() || document;
                  return [...scope.querySelectorAll('.bubble:not(.is-out)')].filter(b => b.isConnected && !b.closest('.sidebar-left, #column-left'));
                }

                function isInRecentBubblesOrKeyboard(el, bubbleCount = 3) {
                  if (!el) return false;
                  if (el.closest('.reply-keyboard, .ReplyKeyboard, .chat-input, .chat-input-wrapper')) return true;
                  const incoming = getActiveIncomingBubbles();
                  if (incoming.length === 0) return !el.closest('.bubble.is-out');
                  const recent = incoming.slice(-bubbleCount);
                  return recent.some(b => b.contains(el));
                }

                function findTasksButton() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 4)) return false;
                    const text = getButtonTextWithEmoji(el);
                    if (/twitter|facebook|tiktok|insta/i.test(text)) return false;
                    return /\btasks?\b/i.test(text);
                  });
                  matches.sort((a, b) =>
                    (a.getBoundingClientRect().width * a.getBoundingClientRect().height) -
                    (b.getBoundingClientRect().width * b.getBoundingClientRect().height)
                  );
                  return matches[0] || null;
                }

                function findCancelButton() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 2)) return false;
                    const text = getButtonTextWithEmoji(el);
                    return /cancel/i.test(text);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function findReturnToMainMenuButton() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 3)) return false;
                    const text = getButtonTextWithEmoji(el);
                    return /return to main menu|main menu|menu/i.test(text);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                let lastKbToggleAt = 0;
                function ensureReplyKeyboardVisibleIfCollapsed() {
                  const now = Date.now();
                  if (now - lastKbToggleAt < 3500) return;
                  const scope = getActiveChatContainer() || document;
                  const rk = scope.querySelector('.reply-keyboard, .ReplyKeyboard');
                  const rkVisible = rk && rk.isConnected && rk.getClientRects().length > 0 && rk.getBoundingClientRect().height > 12;
                  if (rkVisible) return;

                  const toggleSelectors = [
                    '.chat-input button.toggle-reply-markup',
                    '.chat-input button[class*="botkeyboard"]',
                    '.chat-input .tgico-botkeyboard'
                  ];
                  for (const sel of toggleSelectors) {
                    const btn = scope.querySelector(sel);
                    if (btn && btn.isConnected && btn.getClientRects().length > 0) {
                      lastKbToggleAt = now;
                      dispatchFullTap(btn.closest('button') || btn);
                      return;
                    }
                  }
                }

                function findTaskOrHandleCancel() {
                  const taskBtn = findTasksButton();
                  if (taskBtn) return taskBtn;

                  const returnMenuBtn = findReturnToMainMenuButton();
                  if (returnMenuBtn) {
                    if (!returnMenuBtn._clicked) {
                      returnMenuBtn._clicked = true;
                      logTg('Clicking Return to main menu...', 'WARN');
                      dispatchFullTap(returnMenuBtn);
                      setTimeout(() => { delete returnMenuBtn._clicked; }, 3000);
                    }
                    return null;
                  }

                  ensureReplyKeyboardVisibleIfCollapsed();

                  const cancelBtn = findCancelButton();
                  if (cancelBtn) {
                    if (!cancelBtn._clicked) {
                      cancelBtn._clicked = true;
                      logTg('Tasks not found, clicking Cancel...', 'WARN');
                      dispatchFullTap(cancelBtn);
                      setTimeout(() => { delete cancelBtn._clicked; }, 3000);
                    }
                    return null;
                  }
                  return null;
                }

                function findCookiesButtonPayGo() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 2)) return false;
                    const text = getButtonTextWithEmoji(el);
                    return /cookies/i.test(text);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function findCreateInstButtonPayGo() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 3)) return false;
                    const text = getButtonTextWithEmoji(el);
                    return /Create Inst \(2FA\)/i.test(text);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function findDynamicAmountButton() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 3)) return false;
                    const text = getButtonTextWithEmoji(el);
                    if (/2fa|create\s*inst/i.test(text)) return false;
                    return /\(\s*\$\s*0\.0\d+\s*\)/i.test(text);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function findDynamicCreateInstButtonTaskL1() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 3)) return false;
                    const text = getButtonTextWithEmoji(el);
                    if (/2fa/i.test(text)) return false;
                    return (/Create Inst/i.test(text) && /\$\s*0\.0\d+/i.test(text)) || /^Create Inst/i.test(text);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function findFinalStartButton(recentCount = 3) {
                  const scope = getActiveChatContainer() || document;
                  const inlineElements = scope.querySelectorAll(
                    '.bubble:not(.is-out) .reply-markup .reply-markup-button, .reply-markup .reply-markup-button, .reply-markup button, .reply-markup div[role="button"], .InlineButtons button'
                  );
                  const fallbackElements = scope.querySelectorAll(
                    '.reply-keyboard .reply-markup-button, .reply-markup-button, .reply-keyboard button, .reply-keyboard div[role="button"], .ReplyKeyboard button'
                  );

                  const filterStartButtons = list => [...new Set(list)].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, recentCount)) return false;
                    const text = getButtonTextWithEmoji(el);
                    if (!text || text.startsWith('/') || /\/start/i.test(text)) return false;
                    return text === 'Start' || /^Start$/i.test(text) || /^(?!\/)\S*\s*Start$/i.test(text);
                  });

                  let matches = filterStartButtons(inlineElements);
                  if (matches.length === 0) {
                    matches = filterStartButtons(fallbackElements);
                  }
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function findGetCodeButton() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 3)) return false;
                    const text = getButtonTextWithEmoji(el);
                    return /Get\s*code/i.test(text);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function getAllEmailsOnScreen() {
                  const reEmail = /Email:\s*([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,})/gi;
                  const bodyText = getChatAreaText();
                  return [...bodyText.matchAll(reEmail)].map(m => m[1].trim());
                }

                function getAllLoginsOnScreen() {
                  const reLogin = /Login:\s*([^\s\n]+)/gi;
                  const bodyText = getChatAreaText();
                  return [...bodyText.matchAll(reLogin)].map(m => m[1].trim());
                }

                async function executeStepWithVerify(stepName, findBtnFn, isConfirmedFn, fastPoll, myToken) {
                  logTg('Searching: ' + stepName);
                  const pollDelay = fastPoll ? 80 : 400;
                  const maxSearch = fastPoll ? 150 : 180;
                  const isFinalStartStep = /Final Start button/i.test(stepName);

                  let btn = null;
                  for (let i = 0; i < maxSearch; i++) {
                    if (!isAutoActive(myToken)) return false;
                    btn = findBtnFn();
                    if (btn) break;
                    await sleep(pollDelay);
                  }

                  if (!btn) {
                    logTg(stepName + ' not found.', 'ERROR');
                    return false;
                  }

                  if (isFinalStartStep) await sleep(400);
                  let startButtonClicked = false;

                  for (let attempt = 1; attempt <= 30; attempt++) {
                    if (!isAutoActive(myToken)) return false;
                    btn = findBtnFn();

                    if (!btn) {
                      if (isConfirmedFn()) {
                        logTg(stepName + ' confirmed!', 'SUCCESS');
                        return true;
                      }
                      await sleep(900);
                      continue;
                    }

                    const beforeSnap = getChatSnapshotCount();
                    const clickTarget = btn.closest('button, .reply-markup-button') || btn;
                    if (isFinalStartStep) startButtonClicked = true;
                    clickTarget.click();

                    await waitForMessageDelivery(5000, myToken);
                    if (!isAutoActive(myToken)) return false;

                    const waitChecks = isFinalStartStep ? 15 : 20;
                    for (let w = 0; w < waitChecks; w++) {
                      await sleep(250);
                      if (!isAutoActive(myToken)) return false;
                      if (isConfirmedFn()) {
                        logTg(stepName + ' confirmed!', 'SUCCESS');
                        return true;
                      }
                    }

                    const afterSnap = getChatSnapshotCount();
                    if (afterSnap !== beforeSnap && isConfirmedFn()) {
                      return true;
                    }
                  }
                  return false;
                }

                function getActiveChatPeerId() {
                  const activeChat = getActiveChatContainer();
                  if (!activeChat) return '';
                  const direct = activeChat.getAttribute('data-peer-id') || activeChat.dataset?.peerId || '';
                  if (direct) return String(direct).trim();
                  const peerEl = activeChat.querySelector('.topbar [data-peer-id], [data-peer-id]');
                  const innerId = peerEl ? (peerEl.getAttribute('data-peer-id') || peerEl.dataset?.peerId || '') : '';
                  return String(innerId).trim();
                }

                function rememberPeerId(botHandle, peerId) {
                  if (!botHandle || !peerId) return;
                  const clean = String(peerId).trim();
                  if (/^-?\d+$/.test(clean)) {
                    botPeerIdCache[botHandle.toLowerCase()] = clean;
                  }
                }

                function getActiveChatTitleText() {
                  const vw = window.innerWidth || document.documentElement.clientWidth || 440;
                  const activeSelectors = [
                    '.topbar .chat-info .peer-title',
                    '.topbar .peer-title',
                    '.chat-info .peer-title',
                    '.peer-title'
                  ];
                  const activeChat = getActiveChatContainer();
                  if (activeChat) {
                    for (const sel of activeSelectors) {
                      const els = activeChat.querySelectorAll(sel);
                      for (const el of els) {
                        if (!el.isConnected || !el.getClientRects().length) continue;
                        if (el.closest('.sidebar-left, #column-left')) continue;
                        const st = getComputedStyle(el);
                        if (st.display === 'none' || st.visibility === 'hidden' || parseFloat(st.opacity) === 0) continue;
                        const r = el.getBoundingClientRect();
                        if (r.width <= 0 || r.height <= 0 || r.right <= 0 || r.left >= vw - 10) continue;
                        const txt = getButtonTextWithEmoji(el);
                        if (txt) return txt.toLowerCase();
                      }
                    }
                  }
                  const centerTitles = document.querySelectorAll('#column-center .topbar .peer-title, #column-center .chat-info .peer-title');
                  for (const el of centerTitles) {
                    if (!el.isConnected || !el.getClientRects().length) continue;
                    if (el.closest('.sidebar-left, #column-left')) continue;
                    const st = getComputedStyle(el);
                    if (st.display === 'none' || st.visibility === 'hidden' || parseFloat(st.opacity) === 0) continue;
                    const r = el.getBoundingClientRect();
                    if (r.width <= 0 || r.height <= 0 || r.right <= 0 || r.left >= vw - 10) continue;
                    const txt = getButtonTextWithEmoji(el);
                    if (txt) return txt.toLowerCase();
                  }
                  return '';
                }

                function isActiveChatMatching(matchTerms, botHandle) {
                  const activeTitle = getActiveChatTitleText();
                  if (!activeTitle) return false;
                  const matched = matchTerms.some(t => activeTitle.includes(t.toLowerCase()));
                  if (matched && botHandle) {
                    rememberPeerId(botHandle, getActiveChatPeerId());
                  }
                  return matched;
                }

                function findVisibleMobileBackButton() {
                  const activeChat = getActiveChatContainer();
                  const scope = activeChat || document;
                  const vw = window.innerWidth || document.documentElement.clientWidth || 440;
                  const selectors = [
                    '.topbar .sidebar-close-button',
                    '.sidebar-close-button',
                    '.topbar .sidebar-back-button',
                    '.sidebar-back-button',
                    '.topbar button.btn-icon.tgico-left',
                    '.topbar .btn-icon.tgico-left',
                    '.topbar button.btn-icon[class*="left"]',
                    '.topbar button[aria-label*="Back" i]',
                    '.topbar button[aria-label*="Close" i]'
                  ];
                  for (const sel of selectors) {
                    const els = scope.querySelectorAll(sel);
                    for (const el of els) {
                      if (!el.isConnected || !el.getClientRects().length) continue;
                      if (el.closest('.sidebar-left, #column-left')) continue;
                      const rect = el.getBoundingClientRect();
                      const st = getComputedStyle(el);
                      if (rect.width > 10 && rect.height > 10 && rect.left >= -5 && rect.right <= vw && st.display !== 'none' && st.visibility !== 'hidden') {
                        return el.closest('button') || el;
                      }
                    }
                  }
                  if (activeChat) {
                    const topbar = activeChat.querySelector('.topbar');
                    if (topbar) {
                      const tgicoLeft = topbar.querySelector('.tgico-left');
                      if (tgicoLeft) {
                        const btn = tgicoLeft.closest('button, .btn-icon') || tgicoLeft;
                        const r = btn.getBoundingClientRect();
                        if (r.width > 10 && r.height > 10) return btn;
                      }
                      const titleEl = topbar.querySelector('.peer-title, .chat-info');
                      const titleLeft = titleEl ? titleEl.getBoundingClientRect().left : 90;
                      const leftBtns = [...topbar.querySelectorAll('button, .btn-icon')].filter(b => {
                        if (!b.isConnected || !b.getClientRects().length) return false;
                        const st = getComputedStyle(b);
                        if (st.display === 'none' || st.visibility === 'hidden' || st.pointerEvents === 'none') return false;
                        const r = b.getBoundingClientRect();
                        return r.width >= 16 && r.height >= 16 && r.left >= -4 && r.right <= titleLeft + 12;
                      });
                      if (leftBtns.length > 0) {
                        leftBtns.sort((a, b) => a.getBoundingClientRect().left - b.getBoundingClientRect().left);
                        return leftBtns[0];
                      }
                    }
                  }
                  return null;
                }

                function dispatchFullTap(el) {
                  if (!el) return;
                  try {
                    const rect = el.getBoundingClientRect();
                    const cx = Math.round(rect.left + rect.width / 2);
                    const cy = Math.round(rect.top + rect.height / 2);
                    const opts = { bubbles: true, cancelable: true, view: window, clientX: cx, clientY: cy };
                    try { el.dispatchEvent(new PointerEvent('pointerdown', Object.assign({ pointerId: 1, pointerType: 'touch', isPrimary: true }, opts))); } catch (_) {}
                    try { el.dispatchEvent(new MouseEvent('mousedown', opts)); } catch (_) {}
                    try { el.dispatchEvent(new PointerEvent('pointerup', Object.assign({ pointerId: 1, pointerType: 'touch', isPrimary: true }, opts))); } catch (_) {}
                    try { el.dispatchEvent(new MouseEvent('mouseup', opts)); } catch (_) {}
                    el.click();
                  } catch (_) {
                    try { el.click(); } catch (__) {}
                  }
                }

                // Telegram Web K reply-markup buttons react most reliably to direct .click()
                function tapTelegramButton(el, useFullTapFallback = false) {
                  if (!el || !el.isConnected) return false;
                  const target = el.closest('button, .reply-markup-button') || el;
                  try {
                    target.scrollIntoView({ block: 'center', behavior: 'instant' });
                  } catch (_) {}
                  if (useFullTapFallback) {
                    dispatchFullTap(target);
                  } else {
                    try {
                      target.click();
                    } catch (_) {
                      dispatchFullTap(target);
                    }
                  }
                  return true;
                }

                function setNativeInputValue(input, val) {
                  if (!input) return;
                  try {
                    const proto = input instanceof HTMLTextAreaElement ? HTMLTextAreaElement.prototype : HTMLInputElement.prototype;
                    const desc = Object.getOwnPropertyDescriptor(proto, 'value');
                    if (desc && typeof desc.set === 'function') {
                      desc.set.call(input, val);
                    } else {
                      input.value = val;
                    }
                  } catch (_) {
                    input.value = val;
                  }
                  try {
                    input.dispatchEvent(new InputEvent('input', {
                      bubbles: true,
                      cancelable: true,
                      composed: true,
                      inputType: val ? 'insertText' : 'deleteContentBackward',
                      data: val || null
                    }));
                  } catch (_) {
                    input.dispatchEvent(new Event('input', { bubbles: true, composed: true }));
                  }
                  input.dispatchEvent(new Event('change', { bubbles: true, composed: true }));
                }

                async function switchToBotChat(botHandle, matchTerms, myToken, searchQuery) {
                  if (isActiveChatMatching(matchTerms, botHandle)) {
                    return true;
                  }

                  const handleLow = (botHandle || '').toLowerCase();
                  const cachedPeerId = handleLow ? (botPeerIdCache[handleLow] || '') : '';
                  logTg('Switching chat to ' + (botHandle ? ('@' + botHandle) : (searchQuery || '')), 'INFO');

                  const matchesBotRow = (row) => {
                    if (!row || !row.isConnected) return false;
                    if (row.closest('.topbar, #column-center')) return false;
                    const pid = String(row.getAttribute('data-peer-id') || row.dataset?.peerId || '').trim();
                    if (cachedPeerId && pid && pid === cachedPeerId) return true;
                    const titleEl = row.querySelector('.peer-title, .row-title, .title');
                    const titleText = (titleEl ? getButtonTextWithEmoji(titleEl) : '').toLowerCase();
                    const subEl = row.querySelector('.row-subtitle, .dialog-subtitle, .subtitle');
                    const subText = (subEl ? getButtonTextWithEmoji(subEl) : '').toLowerCase();
                    const rowFull = getButtonTextWithEmoji(row).toLowerCase();
                    const hrefText = (row.getAttribute('href') || '').toLowerCase();
                    if (titleText && matchTerms.some(t => titleText.includes(t.toLowerCase()))) return true;
                    if (handleLow && (hrefText.includes(handleLow) || subText.includes(handleLow) || rowFull.includes('@' + handleLow))) return true;
                    return false;
                  };

                  const tapRowAndWait = async (row, sourceLabel) => {
                    try {
                      const pid = row.getAttribute('data-peer-id') || row.dataset?.peerId || '';
                      if (pid) rememberPeerId(botHandle, pid);
                      row.scrollIntoView({ block: 'center', behavior: 'instant' });
                      await sleep(120);
                      dispatchFullTap(row);
                      for (let w = 0; w < 16; w++) {
                        if (!isAnyAutoActive(myToken)) return false;
                        await sleep(200);
                        if (isActiveChatMatching(matchTerms, botHandle)) {
                          logTg('Switched via ' + sourceLabel + ' to ' + (botHandle ? '@' + botHandle : 'target bot') + '!', 'SUCCESS');
                          return true;
                        }
                      }
                    } catch (_) {}
                    return false;
                  };

                  // 1. Try Telegram Web K hash navigation (cached peerId first, then @handle)
                  // Never reset hash to '#' — wait only if hash was changed or already targeting this bot
                  const hashCandidates = [];
                  if (cachedPeerId) hashCandidates.push('#' + cachedPeerId);
                  if (botHandle) hashCandidates.push('#@' + botHandle);
                  for (const targetHash of hashCandidates) {
                    if (!isAnyAutoActive(myToken)) return false;
                    try {
                      if ((window.location.hash || '').toLowerCase() !== targetHash.toLowerCase()) {
                        window.location.hash = targetHash;
                      }
                      for (let w = 0; w < 6; w++) {
                        if (!isAnyAutoActive(myToken)) return false;
                        await sleep(200);
                        if (isActiveChatMatching(matchTerms, botHandle)) {
                          logTg('Opened @' + (botHandle || targetHash) + ' via hash!', 'SUCCESS');
                          return true;
                        }
                      }
                    } catch (_) {}
                  }

                  // 2. If another chat is open on screen, tap Back ONCE to reveal chatlist
                  if (!isActiveChatMatching(matchTerms, botHandle)) {
                    const openTitle = getActiveChatTitleText();
                    if (openTitle) {
                      const backBtn = findVisibleMobileBackButton();
                      if (backBtn) {
                        dispatchFullTap(backBtn);
                        for (let bWait = 0; bWait < 8; bWait++) {
                          if (!isAnyAutoActive(myToken)) return false;
                          await sleep(150);
                          if (isActiveChatMatching(matchTerms, botHandle)) return true;
                          if (!getActiveChatTitleText()) break;
                        }
                        await sleep(250);
                      }
                    }
                  }

                  // Clear any leftover search query first so normal chatlist is visible
                  const clearSearchBtn = document.querySelector('.sidebar-header .input-search-clear, .input-search-clear, .sidebar-left .btn-icon.tgico-close');
                  if (clearSearchBtn && clearSearchBtn.getClientRects().length > 0) {
                    dispatchFullTap(clearSearchBtn);
                    await sleep(250);
                  }

                  // Scroll chatlist to top so recent bots appear
                  const scrollables = document.querySelectorAll('#chatlist-container .scrollable, .chatlist-top .scrollable, #folders-container .scrollable');
                  scrollables.forEach(s => { try { s.scrollTop = 0; } catch (_) {} });

                  // 3. Scan existing chatlist rows
                  for (let attempt = 0; attempt < 4; attempt++) {
                    if (!isAnyAutoActive(myToken)) return false;
                    if (isActiveChatMatching(matchTerms, botHandle)) return true;
                    const chatRows = document.querySelectorAll('#chatlist-container a.row, .chatlist-chat, a.row[data-peer-id], .sidebar-left a.row');
                    for (const chat of chatRows) {
                      if (matchesBotRow(chat)) {
                        if (await tapRowAndWait(chat, 'chatlist')) return true;
                      }
                    }
                    await sleep(300);
                  }

                  // 4. Search bar fallback in sidebar (@botHandle first, then title query)
                  const queries = [];
                  if (botHandle) queries.push('@' + botHandle);
                  if (searchQuery && searchQuery.trim()) queries.push(searchQuery.trim());
                  for (const q of queries) {
                    if (!isAnyAutoActive(myToken)) return false;
                    const searchInput = document.querySelector('.sidebar-header input.input-search, .input-search input, input.input-search, #chatlist-container input[type="search"], .sidebar-left input');
                    if (searchInput && searchInput.isConnected) {
                      try {
                        dispatchFullTap(searchInput);
                        searchInput.focus();
                        setNativeInputValue(searchInput, '');
                        await sleep(120);
                        setNativeInputValue(searchInput, q);
                        for (let sAttempt = 0; sAttempt < 7; sAttempt++) {
                          await sleep(450);
                          if (!isAnyAutoActive(myToken)) return false;
                          if (isActiveChatMatching(matchTerms, botHandle)) return true;
                          const searchRows = document.querySelectorAll('#search-container a.row, .search-group a.row, .chatlist-chat, a.row[data-peer-id], .sidebar-left a.row');
                          for (const chat of searchRows) {
                            if (matchesBotRow(chat)) {
                              if (await tapRowAndWait(chat, 'search')) return true;
                            }
                          }
                        }
                        setNativeInputValue(searchInput, '');
                      } catch (_) {}
                    }
                  }

                  logTg('Could not switch to ' + (botHandle ? '@' + botHandle : 'bot') + ' yet; will retry.', 'WARN');
                  return false;
                }

                async function waitForBotChatReady(matchTerms, myToken, botHandle) {
                  for (let i = 0; i < 30; i++) {
                    if (!isAnyAutoActive(myToken)) return false;
                    const txt = document.body?.innerText || '';
                    if (!txt.includes('Updating') && (!matchTerms || isActiveChatMatching(matchTerms, botHandle))) break;
                    await sleep(350);
                  }
                  await sleep(500);
                  return isAnyAutoActive(myToken) && (!matchTerms || isActiveChatMatching(matchTerms, botHandle));
                }

                async function runTaskL1Flow(myToken) {
                  const takslyTerms = ['taksly', 'taskl1'];
                  logTg('Starting Taksly Bot flow...', 'INFO');
                  const switched = await switchToBotChat('Taskl1_bot', takslyTerms, myToken);
                  if (!switched || !(await waitForBotChatReady(takslyTerms, myToken))) return;

                  const step1Ok = await executeStepWithVerify(
                    'Tasks / Cancel (Taksly)',
                    () => isActiveChatMatching(takslyTerms) ? findTaskOrHandleCancel() : null,
                    () => isActiveChatMatching(takslyTerms) && !!findDynamicAmountButton(),
                    false,
                    myToken
                  );
                  if (!step1Ok || !isAutoActive(myToken)) return;

                  const step2Ok = await executeStepWithVerify(
                    'Amount button ($0.0...)',
                    () => isActiveChatMatching(takslyTerms) ? findDynamicAmountButton() : null,
                    () => isActiveChatMatching(takslyTerms) && !!findDynamicCreateInstButtonTaskL1(),
                    false,
                    myToken
                  );
                  if (!step2Ok || !isAutoActive(myToken)) return;

                  const step3Ok = await executeStepWithVerify(
                    'Create Inst (Taksly)',
                    () => isActiveChatMatching(takslyTerms) ? findDynamicCreateInstButtonTaskL1() : null,
                    () => isActiveChatMatching(takslyTerms) && !!findFinalStartButton(),
                    false,
                    myToken
                  );
                  if (!step3Ok || !isAutoActive(myToken)) return;

                  const allLoginsBefore = getAllLoginsOnScreen();
                  const lastLoginBefore = allLoginsBefore.length > 0 ? allLoginsBefore[allLoginsBefore.length - 1] : '';

                  const step4Ok = await executeStepWithVerify(
                    'Final Start button (Taksly)',
                    () => isActiveChatMatching(takslyTerms) ? findFinalStartButton() : null,
                    () => {
                      if (!isActiveChatMatching(takslyTerms)) return false;
                      const cur = getAllLoginsOnScreen();
                      const latest = cur.length > 0 ? cur[cur.length - 1] : '';
                      return latest && latest !== lastLoginBefore;
                    },
                    true,
                    myToken
                  );
                  if (!step4Ok || !isAutoActive(myToken)) return;

                  logTg('Waiting for new Login username...', 'INFO');
                  for (let i = 0; i < 60; i++) {
                    if (!isAutoActive(myToken)) return;
                    const curLogins = getAllLoginsOnScreen();
                    const latestLogin = curLogins.length > 0 ? curLogins[curLogins.length - 1] : '';
                    if (latestLogin && latestLogin !== lastLoginBefore) {
                      logTg('Captured username: ' + latestLogin, 'SUCCESS');
                      if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onUsernameCaptured === 'function') {
                        window.AndroidTgBridge.onUsernameCaptured(latestLogin);
                      }
                      await runPayGoeasyFlow(myToken);
                      return;
                    }
                    await sleep(500);
                  }
                }

                async function runPayGoeasyFlow(myToken) {
                  const paygoTerms = ['paygobot', 'paygoeasy', 'paygo'];
                  logTg('Starting PayGoBot email flow...', 'INFO');
                  const switched = await switchToBotChat('PayGoeasy_bot', paygoTerms, myToken);
                  if (!switched || !(await waitForBotChatReady(paygoTerms, myToken))) return;

                  const hasCookiesOrCreate = () =>
                    isActiveChatMatching(paygoTerms) && (!!findCookiesButtonPayGo() || !!findCreateInstButtonPayGo() || !!findFinalStartButton());

                  if (!hasCookiesOrCreate()) {
                    const step1Ok = await executeStepWithVerify(
                      'Tasks / Cancel (PayGoBot)',
                      () => isActiveChatMatching(paygoTerms) ? findTaskOrHandleCancel() : null,
                      () => hasCookiesOrCreate(),
                      false,
                      myToken
                    );
                    if (!step1Ok || !isAutoActive(myToken)) return;
                  }

                  if (findCookiesButtonPayGo() && !findCreateInstButtonPayGo() && !findFinalStartButton()) {
                    const cookiesStepOk = await executeStepWithVerify(
                      'Cookies (PayGoBot)',
                      () => isActiveChatMatching(paygoTerms) ? findCookiesButtonPayGo() : null,
                      () => isActiveChatMatching(paygoTerms) && (!!findCreateInstButtonPayGo() || !!findFinalStartButton()),
                      false,
                      myToken
                    );
                    if (!cookiesStepOk || !isAutoActive(myToken)) return;
                  }

                  if (findCreateInstButtonPayGo() && !findFinalStartButton()) {
                    const step2Ok = await executeStepWithVerify(
                      'Create Inst (2FA)',
                      () => isActiveChatMatching(paygoTerms) ? findCreateInstButtonPayGo() : null,
                      () => isActiveChatMatching(paygoTerms) && !!findFinalStartButton(),
                      false,
                      myToken
                    );
                    if (!step2Ok || !isAutoActive(myToken)) return;
                  }

                  const allEmailsBefore = getAllEmailsOnScreen();
                  const lastEmailBefore = allEmailsBefore.length > 0 ? allEmailsBefore[allEmailsBefore.length - 1] : '';

                  const step3Ok = await executeStepWithVerify(
                    'Final Start button (PayGoBot)',
                    () => isActiveChatMatching(paygoTerms) ? findFinalStartButton() : null,
                    () => {
                      if (!isActiveChatMatching(paygoTerms)) return false;
                      const cur = getAllEmailsOnScreen();
                      const latest = cur.length > 0 ? cur[cur.length - 1] : '';
                      return latest && latest !== lastEmailBefore;
                    },
                    true,
                    myToken
                  );
                  if (!step3Ok || !isAutoActive(myToken)) return;

                  logTg('Waiting for new Email...', 'INFO');
                  for (let i = 0; i < 45; i++) {
                    if (!isAutoActive(myToken)) return;
                    const curEmails = getAllEmailsOnScreen();
                    const latestEmail = curEmails.length > 0 ? curEmails[curEmails.length - 1] : '';
                    if (latestEmail && latestEmail !== lastEmailBefore) {
                      const st = readBridgeState();
                      const existingBlocked = Array.isArray(st.igBlockedOtps) ? st.igBlockedOtps : [];
                      const blockedSet = new Set([
                        ...existingBlocked,
                        ...extractSixDigitCodesFromText(getChatAreaText())
                      ]);
                      logTg('Captured Email: ' + latestEmail + ' -> Opening Main Browser!', 'SUCCESS');
                      if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onEmailCaptured === 'function') {
                        window.AndroidTgBridge.onEmailCaptured(latestEmail, JSON.stringify([...blockedSet]));
                      }
                      return;
                    }
                    await sleep(350);
                  }
                }

                async function runPayGoOtpFlow(myToken) {
                  const paygoTerms = ['paygobot', 'paygoeasy', 'paygo'];
                  logTg('OTP requested -> switching to PayGoBot...', 'INFO');
                  const switched = await switchToBotChat('PayGoeasy_bot', paygoTerms, myToken);
                  if (!switched || !(await waitForBotChatReady(paygoTerms, myToken))) return;

                  const st = readBridgeState();
                  const savedBlocked = Array.isArray(st.igBlockedOtps) ? st.igBlockedOtps : [];
                  const blockedOldCodes = new Set(
                    [st.igOtp, st.igLastFilledOtp, ...savedBlocked].filter(c => /^[0-9]{6}$/.test(String(c)))
                  );

                  const chatTextBefore = getChatAreaText();
                  const allOtpsBefore = extractSixDigitCodesFromText(chatTextBefore);
                  allOtpsBefore.forEach(c => blockedOldCodes.add(c));

                  if (window.AndroidTgBridge && typeof window.AndroidTgBridge.updateBlockedOtps === 'function') {
                    window.AndroidTgBridge.updateBlockedOtps(JSON.stringify([...blockedOldCodes]));
                  }

                  const snapshotBeforeClick = getChatSnapshotCount();
                  const codeCountBeforeClick = allOtpsBefore.length;

                  let codeBtn = null;
                  for (let i = 0; i < 30; i++) {
                    if (!isAutoActive(myToken)) return;
                    codeBtn = findGetCodeButton();
                    if (codeBtn && codeBtn.getClientRects().length > 0) {
                      break;
                    }
                    await sleep(800);
                  }

                  let getCodeClickedAt = Date.now();
                  if (codeBtn) {
                    const latestBeforeClick = extractSixDigitCodesFromText(getChatAreaText());
                    latestBeforeClick.forEach(c => blockedOldCodes.add(c));
                    if (window.AndroidTgBridge && typeof window.AndroidTgBridge.updateBlockedOtps === 'function') {
                      window.AndroidTgBridge.updateBlockedOtps(JSON.stringify([...blockedOldCodes]));
                    }
                    codeBtn.scrollIntoView({ block: 'center' });
                    await sleep(250);
                    getCodeClickedAt = Date.now();
                    logTg('Clicking Get code button once...', 'SUCCESS');
                    codeBtn.click();
                    await waitForMessageDelivery(6000, myToken);
                  } else {
                    logTg('Get code button not found; listening for new OTP...', 'WARN');
                  }

                  for (let attempt = 0; attempt < 120; attempt++) {
                    if (!isAutoActive(myToken)) return;
                    if (Date.now() - getCodeClickedAt < 1500) {
                      await sleep(400);
                      continue;
                    }
                    if ((document.body.innerText || '').includes('Updating')) {
                      await sleep(900);
                      continue;
                    }

                    const currentChatText = getChatAreaText();
                    const currentCodes = extractSixDigitCodesFromText(currentChatText);
                    const currentSnapshot = getChatSnapshotCount();
                    const chatChangedAfterClick = currentSnapshot !== snapshotBeforeClick || currentCodes.length > codeCountBeforeClick;

                    const freshCandidates = currentCodes.filter(c => !blockedOldCodes.has(c));
                    const newestFreshOtp = freshCandidates.length > 0 ? freshCandidates[freshCandidates.length - 1] : null;

                    if (newestFreshOtp && chatChangedAfterClick) {
                      blockedOldCodes.add(newestFreshOtp);
                      logTg('Fresh OTP captured: ' + newestFreshOtp + ' -> Returning to Main Browser!', 'SUCCESS');
                      if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onOtpCaptured === 'function') {
                        window.AndroidTgBridge.onOtpCaptured(newestFreshOtp, JSON.stringify([...blockedOldCodes]));
                      }
                      return;
                    }
                    await sleep(2000);
                  }
                  logTg('Timeout waiting for fresh OTP.', 'ERROR');
                }

                function findMessageInputF2() {
                  const scope = getActiveChatContainer() || document;
                  const activeContainers = [
                    '.chat-input div.input-message-input[contenteditable="true"]',
                    'div.input-message-input[contenteditable="true"]'
                  ];
                  for (const sel of activeContainers) {
                    const elements = scope.querySelectorAll(sel);
                    for (const el of elements) {
                      if (!el.isConnected || !el.getClientRects().length) continue;
                      if (el.closest('.sidebar-left, #column-left')) continue;
                      const r = el.getBoundingClientRect();
                      const st = getComputedStyle(el);
                      if (r.width > 20 && r.height > 10 && r.right > 0 && r.left < window.innerWidth && st.display !== 'none' && st.visibility !== 'hidden') {
                        return el;
                      }
                    }
                  }
                  return null;
                }

                function findSendButtonF2() {
                  const scope = getActiveChatContainer() || document;
                  const selectors = [
                    '.chat-input button.btn-send',
                    '.btn-send-container button.btn-send',
                    '.chat-input button.btn-circle.send',
                    'button.btn-send',
                    'button.btn-circle.send',
                    '.btn-send',
                    'button.send',
                    '.chat-input button[aria-label*="Send" i]'
                  ];
                  for (const selector of selectors) {
                    const elements = scope.querySelectorAll(selector);
                    for (const el of elements) {
                      if (!el.isConnected || !el.getClientRects().length || el.disabled) continue;
                      const cls = (el.className || '').toString().toLowerCase();
                      if (cls.includes('record') || cls.includes('microphone') || cls.includes('btn-scheduled')) continue;
                      const st = getComputedStyle(el);
                      if (st.display === 'none' || st.visibility === 'hidden' || st.pointerEvents === 'none' || parseFloat(st.opacity) < 0.2) {
                        continue;
                      }
                      const r = el.getBoundingClientRect();
                      if (r.width >= 18 && r.height >= 18 && r.right > 0 && r.left < window.innerWidth + 10) {
                        return el;
                      }
                    }
                  }
                  return null;
                }

                async function sendTextRobustF2(textToSend, myToken) {
                  let input = null;
                  for (let i = 0; i < 100; i++) {
                    if (!isAnyAutoActive(myToken)) return false;
                    input = findMessageInputF2();
                    if (input) break;
                    await sleep(60);
                  }
                  if (!input) return false;

                  dispatchFullTap(input);
                  input.focus();
                  await sleep(80);

                  try {
                    const selection = window.getSelection();
                    const range = document.createRange();
                    range.selectNodeContents(input);
                    selection.removeAllRanges();
                    selection.addRange(range);
                    document.execCommand('delete', false, null);
                    document.execCommand('insertText', false, textToSend);
                  } catch (_) {}

                  const currentAfterExec = (input.innerText || input.textContent || '').trim();
                  if (currentAfterExec !== textToSend.trim()) {
                    input.textContent = textToSend;
                  }

                  try {
                    input.dispatchEvent(new InputEvent('input', {
                      bubbles: true,
                      cancelable: true,
                      composed: true,
                      inputType: 'insertText',
                      data: textToSend
                    }));
                  } catch (_) {
                    input.dispatchEvent(new Event('input', { bubbles: true, composed: true }));
                  }
                  input.dispatchEvent(new Event('change', { bubbles: true, composed: true }));
                  input.dispatchEvent(new KeyboardEvent('keyup', { bubbles: true, cancelable: true, key: 'a' }));

                  const insertedText = (input.innerText || input.textContent || '').trim();
                  if (!insertedText) {
                    return false;
                  }

                  // Wait for mobile microphone icon to morph into the Send paper-plane button
                  for (let attempt = 0; attempt < 8; attempt++) {
                    if (!isAnyAutoActive(myToken)) return false;
                    await sleep(300);

                    const remainingText = (input.innerText || input.textContent || '').trim();
                    if (remainingText.length === 0) {
                      logTg('Message sent (input cleared)!', 'SUCCESS');
                      return true;
                    }

                    const sendBtn = findSendButtonF2();
                    if (sendBtn) {
                      logTg('Clicking mobile Send button (attempt ' + (attempt + 1) + ')...', 'INFO');
                      dispatchFullTap(sendBtn);
                      const innerIcon = sendBtn.querySelector('span, svg, .tgico-send');
                      if (innerIcon) {
                        try { innerIcon.click(); } catch (_) {}
                      }
                      await sleep(350);
                    }

                    const afterTapText = (input.innerText || input.textContent || '').trim();
                    if (afterTapText.length === 0) {
                      logTg('Cookie message sent via Send button!', 'SUCCESS');
                      return true;
                    }

                    ['keydown', 'keypress', 'keyup'].forEach(eventName => {
                      input.dispatchEvent(new KeyboardEvent(eventName, {
                        key: 'Enter',
                        code: 'Enter',
                        keyCode: 13,
                        which: 13,
                        shiftKey: false,
                        bubbles: true,
                        cancelable: true,
                        composed: true
                      }));
                    });
                    await sleep(250);

                    if ((input.innerText || input.textContent || '').trim().length === 0) {
                      logTg('Cookie message sent via Enter!', 'SUCCESS');
                      return true;
                    }
                  }

                  return (input.innerText || input.textContent || '').trim().length === 0;
                }

                function findAccountRegisteredButton() {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll('button, div[role="button"], .reply-markup-button');
                  const matches = [...elements].filter(el => {
                    if (!isRealTelegramButtonF2(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, 3)) return false;
                    const text = getButtonTextWithEmoji(el);
                    return /Account registered/i.test(text);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function countSuccessMessages(text) {
                  const matches = text.match(/account successfully created|your report has been received|report has been received/gi);
                  return matches ? matches.length : 0;
                }

                function countOutgoingBubblesInActiveChat() {
                  const scope = getActiveChatContainer() || document;
                  return scope.querySelectorAll('.bubble.is-out').length;
                }

                async function runCookieSenderFlow(cookies, myToken) {
                  const takslyTerms = ['taksly', 'taskl1'];
                  logTg('Sending Instagram cookies to Taksly Bot...', 'INFO');
                  const switched = await switchToBotChat('Taskl1_bot', takslyTerms, myToken);
                  if (!switched || !(await waitForBotChatReady(takslyTerms, myToken))) return;

                  let sentCookies = false;
                  for (let attempt = 0; attempt < 200; attempt++) {
                    if (!isAutoActive(myToken)) return;
                    if (!isActiveChatMatching(takslyTerms)) {
                      const ok = await switchToBotChat('Taskl1_bot', takslyTerms, myToken);
                      if (!ok) return;
                    }
                    const incoming = getActiveIncomingBubbles();
                    const recentText = incoming.slice(-3).map(b => b.innerText || b.textContent || '').join('\n').toLowerCase();
                    const chatText = getChatAreaText().toLowerCase();
                    if (recentText.includes('please send the account') || chatText.includes('please send the account')) {
                      await sleep(450);
                      sentCookies = await sendTextRobustF2(cookies, myToken);
                      if (sentCookies) {
                        logTg('Cookies pasted & sent. Waiting for Account registered button...', 'SUCCESS');
                        break;
                      }
                    }
                    await sleep(250);
                  }

                  if (!sentCookies) {
                    logTg('Could not send cookies to Taksly Bot.', 'WARN');
                    return;
                  }

                  for (let attempt = 0; attempt < 250; attempt++) {
                    if (!isAutoActive(myToken)) return;
                    const btn = findAccountRegisteredButton();
                    if (btn) {
                      const incomingBefore = getActiveIncomingBubbles();
                      const initialIncomingCount = incomingBefore.length;
                      const initialLastIncomingText = initialIncomingCount > 0
                        ? (incomingBefore[initialIncomingCount - 1].innerText || '').replace(/\s+/g, ' ').trim()
                        : '';
                      const initialSuccessCount = countSuccessMessages(getChatAreaText());
                      const initialOutCount = countOutgoingBubblesInActiveChat();

                      logTg('Clicking Account registered...', 'SUCCESS');
                      dispatchFullTap(btn);

                      let replyConfirmed = false;
                      let retriedTap = false;

                      for (let w = 0; w < 240; w++) {
                        if (!isAutoActive(myToken)) return;
                        await sleep(500);

                        const currentChatText = getChatAreaText();
                        const currentSuccessCount = countSuccessMessages(currentChatText);
                        const incomingNow = getActiveIncomingBubbles();
                        const lastIncomingNow = incomingNow.length > 0
                          ? (incomingNow[incomingNow.length - 1].innerText || '').replace(/\s+/g, ' ').trim()
                          : '';

                        const hasNewIncomingBubble =
                          incomingNow.length > initialIncomingCount &&
                          lastIncomingNow.length > 0 &&
                          !/press the button to confirm registration/i.test(lastIncomingNow);

                        const hasModifiedReply =
                          lastIncomingNow !== initialLastIncomingText &&
                          /received|created|confirmed|approved|success|please wait|task|menu/i.test(lastIncomingNow);

                        if (currentSuccessCount > initialSuccessCount || hasNewIncomingBubble || hasModifiedReply) {
                          replyConfirmed = true;
                          logTg('Bot reply/confirmation received! Restarting from Tasks (no refresh)...', 'SUCCESS');
                          break;
                        }

                        // Retry tap once if outgoing click didn't send yet after 8s
                        if (!retriedTap && w === 16 && countOutgoingBubblesInActiveChat() === initialOutCount) {
                          const retryBtn = findAccountRegisteredButton();
                          if (retryBtn) {
                            retriedTap = true;
                            logTg('Retrying Account registered tap...', 'WARN');
                            dispatchFullTap(retryBtn);
                          }
                        }
                      }

                      if (!replyConfirmed) {
                        logTg('Timed out waiting for Account registered confirmation reply.', 'WARN');
                        return;
                      }

                      if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onCookiesConfirmed === 'function') {
                        window.AndroidTgBridge.onCookiesConfirmed();
                      }
                      readBridgeState();
                      setTimeout(() => {
                        if (isAutoActive() && typeof window.__tgCheckAndDispatch === 'function') {
                          window.__tgCheckAndDispatch();
                        }
                      }, 450);
                      return;
                    }
                    await sleep(250);
                  }
                }

                // ==================== xAuto (Master Mine Income X + Taksly Bot) ====================

                function getIncomingBubbleKey(bubble, fallbackIdx) {
                  if (!bubble) return '';
                  const mid = bubble.getAttribute('data-mid') || bubble.dataset?.mid || bubble.querySelector('[data-mid]')?.getAttribute('data-mid') || '';
                  if (mid) return 'mid:' + mid;
                  const txt = (bubble.innerText || bubble.textContent || '').replace(/\s+/g, ' ').trim();
                  return 'idx:' + fallbackIdx + ':' + txt.slice(0, 60);
                }

                function extractCleanTextFromBubbleX(bubble) {
                  if (!bubble) return '';
                  const parts = [];
                  const walk = (node) => {
                    if (!node) return;
                    if (node.nodeType === 3) {
                      const v = node.nodeValue || '';
                      if (v) parts.push(v);
                      return;
                    }
                    if (node.nodeType !== 1) return;
                    if (node.matches && node.matches('.time, .time-inner, .message-time, .reactions, .reply-markup, .InlineButtons, .message-views, [class*="time-"]')) {
                      return;
                    }
                    const tag = node.tagName;
                    const isBlock = tag === 'DIV' || tag === 'P' || tag === 'BR' || tag === 'LI' || tag === 'CODE' || tag === 'PRE';
                    if (isBlock) parts.push(' ');
                    const ch = node.childNodes;
                    for (let i = 0; i < ch.length; i++) walk(ch[i]);
                    if (isBlock) parts.push(' ');
                  };
                  walk(bubble);
                  return parts.join('').replace(/\s+/g, ' ').trim();
                }

                function extractXBubbleOtpCodes(bubble) {
                  if (!bubble) return [];
                  const codes = [];
                  const addCode = (c) => {
                    if (/^[0-9]{6}$/.test(c)) codes.push(c);
                  };
                  try {
                    const codeEls = bubble.querySelectorAll('code, pre, .monospace-text, [class*="monospace"], strong, b');
                    codeEls.forEach(el => {
                      if (el.closest('.time, .time-inner, .message-time, .reply-markup, .InlineButtons')) return;
                      const t = (el.innerText || el.textContent || '').trim();
                      extractSixDigitCodesFromText(t).forEach(addCode);
                    });
                  } catch (_) {}
                  const cleanTxt = extractCleanTextFromBubbleX(bubble);
                  extractSixDigitCodesFromText(cleanTxt).forEach(addCode);
                  const raw = (bubble.innerText || bubble.textContent || '');
                  const splitTimeRaw = raw.replace(/([0-9]{6})(?=(?:[01]?\d|2[0-3]):[0-5]\d(?:\s*[AP]M)?)/gi, '$1 ');
                  extractSixDigitCodesFromText(splitTimeRaw).forEach(addCode);
                  return [...new Set(codes)];
                }

                function getAllActiveIncomingOtpCodesX() {
                  const out = [];
                  getActiveIncomingBubbles().forEach(b => {
                    extractXBubbleOtpCodes(b).forEach(c => out.push(c));
                  });
                  return out;
                }

                function getLastIncomingBubbleKey() {
                  const incoming = getActiveIncomingBubbles();
                  if (incoming.length === 0) return '';
                  return getIncomingBubbleKey(incoming[incoming.length - 1], incoming.length - 1);
                }

                function getIncomingBubblesAfterKey(prevKey) {
                  const incoming = getActiveIncomingBubbles();
                  if (incoming.length === 0) return [];
                  if (!prevKey) return incoming;
                  for (let i = incoming.length - 1; i >= 0; i--) {
                    const k = getIncomingBubbleKey(incoming[i], i);
                    if (k === prevKey) {
                      return incoming.slice(i + 1);
                    }
                  }
                  if (prevKey.startsWith('mid:')) {
                    const prevMid = parseFloat(prevKey.slice(4));
                    if (!isNaN(prevMid)) {
                      return incoming.filter(b => {
                        const rawMid = b.getAttribute('data-mid') || b.dataset?.mid || b.querySelector('[data-mid]')?.getAttribute('data-mid') || '';
                        const m = parseFloat(rawMid);
                        return !isNaN(m) && m > prevMid;
                      });
                    }
                  }
                  if (prevKey.startsWith('idx:')) {
                    const parts = prevKey.split(':');
                    const prevIdx = parseInt(parts[1], 10);
                    if (!isNaN(prevIdx) && incoming.length > prevIdx + 1) {
                      return incoming.slice(prevIdx + 1);
                    }
                  }
                  return [];
                }

                function findTelegramButtonByMatcher(matcherFn, recentCount = 4) {
                  const scope = getActiveChatContainer() || document;
                  const elements = scope.querySelectorAll(
                    '.reply-keyboard button, .reply-keyboard .reply-markup-button, .ReplyKeyboard button, .reply-markup button, .reply-markup-button, button, div[role="button"]'
                  );
                  const matches = [...new Set(elements)].filter(el => {
                    if (!isRealTelegramButton(el)) return false;
                    if (!isInRecentBubblesOrKeyboard(el, recentCount)) return false;
                    const txt = getButtonTextWithEmoji(el);
                    return matcherFn(txt, el);
                  });
                  if (matches.length === 0) return null;
                  matches.sort((a, b) => b.getBoundingClientRect().top - a.getBoundingClientRect().top);
                  return matches[0];
                }

                function findMmxTasksButton() {
                  return findTelegramButtonByMatcher(txt => {
                    const low = txt.toLowerCase();
                    if (low.includes('twitter') || low.includes('facebook') || low.includes('tiktok') || low.includes('insta')) return false;
                    return /\btasks?\b/i.test(txt);
                  }, 4);
                }

                function findMmxTwitterTaskButton(recentCount = 2) {
                  return findTelegramButtonByMatcher(txt => /twitter\s*task/i.test(txt), recentCount);
                }

                function findMmxTwitter2faCookButton(recentCount = 2) {
                  return findTelegramButtonByMatcher(txt => {
                    const low = txt.toLowerCase();
                    return low.includes('twitter') && low.includes('2fa') && low.includes('cook');
                  }, recentCount);
                }

                function findMmxBackButton() {
                  return findTelegramButtonByMatcher(txt => /\bback\b/i.test(txt) && !/2fa|task|twitter/i.test(txt), 3);
                }

                function findMmx2faSetButton(recentCount = 2) {
                  return findTelegramButtonByMatcher(txt => {
                    const low = txt.toLowerCase();
                    if (low.includes('twitter') || low.includes('extra 2fa') || low.includes('cook') || low.includes('create')) return false;
                    return /set\s*2fa|2fa\s*set/i.test(txt);
                  }, recentCount);
                }

                function findAccountCreationDoneButton(recentCount = 2) {
                  return findTelegramButtonByMatcher(txt => /account\s*creation\s*done/i.test(txt), recentCount);
                }

                function findTakslyCookieCategoryButton(recentCount = 2) {
                  return findTelegramButtonByMatcher(txt => {
                    if (/create\s*twitter|create\s*inst|2fa/i.test(txt)) return false;
                    const hasPrice = /\$\s*\d+\.\d+/i.test(txt);
                    const hasCookieEmoji = txt.includes('\uD83C\uDF6A') || /cookie/i.test(txt);
                    return hasCookieEmoji && hasPrice;
                  }, recentCount) || findTelegramButtonByMatcher(txt => {
                    if (/create\s*twitter|create\s*inst|2fa|facebook|twitter|instagram|tiktok|withdraw|balance|profile|referral|cancel|return|main\s*menu|support|setting|language/i.test(txt)) return false;
                    return /\(\s*\$\s*\d+\.\d+\s*\)/i.test(txt) || /\$\s*\d+\.\d+/i.test(txt);
                  }, recentCount) || findTelegramButtonByMatcher(txt => {
                    if (/create\s*twitter|create\s*inst|2fa|facebook|twitter|instagram|tiktok|cancel|menu/i.test(txt)) return false;
                    return txt.includes('\uD83C\uDF6A');
                  }, recentCount);
                }

                function findTakslyCreateTwitter2faButton(recentCount = 2) {
                  return findTelegramButtonByMatcher(txt => {
                    return /create\s*twitter\s*\(?\s*2fa\s*\)?/i.test(txt) || (/create\s*twitter/i.test(txt) && /2fa/i.test(txt));
                  }, recentCount);
                }

                function findGetExtra2faCodeButton(recentCount = 2) {
                  return findTelegramButtonByMatcher(txt => {
                    return /get\s*extra\s*2fa\s*code/i.test(txt) || (/extra\s*2fa/i.test(txt) && /email/i.test(txt));
                  }, recentCount);
                }

                function findSignupGetCodeButton(recentCount = 2) {
                  return findTelegramButtonByMatcher(txt => {
                    return /get\s*code/i.test(txt) && !/extra\s*2fa/i.test(txt);
                  }, recentCount);
                }

                function parseXCredentialsFromText(text) {
                  if (!text) return null;
                  const uMatch = text.match(/Username:\s*@?([A-Za-z0-9_.-]+)/i);
                  const pMatch = text.match(/Password:\s*([^\s\r\n]+)/i);
                  if (uMatch && pMatch && uMatch[1] && pMatch[1]) {
                    return { username: uMatch[1].trim(), password: pMatch[1].trim() };
                  }
                  return null;
                }

                function parseEmailFromText(text) {
                  if (!text) return '';
                  const m = text.match(/Email:\s*([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,})/i);
                  return m && m[1] ? m[1].trim() : '';
                }

                async function executeXStepWithVerify(stepName, findBtnFn, isConfirmedFn, fastPoll, myToken) {
                  logTg('xAuto searching: ' + stepName);
                  const pollDelay = fastPoll ? 100 : 350;
                  const maxSearch = fastPoll ? 120 : 120;

                  let btn = null;
                  for (let i = 0; i < maxSearch; i++) {
                    if (!isXAutoActive(myToken)) return false;
                    if (isConfirmedFn()) return true;
                    btn = findBtnFn();
                    if (btn) break;
                    ensureReplyKeyboardVisibleIfCollapsed();
                    await sleep(pollDelay);
                  }
                  if (!btn) {
                    logTg('xAuto ' + stepName + ' not found.', 'ERROR');
                    return false;
                  }

                  for (let attempt = 1; attempt <= 20; attempt++) {
                    if (!isXAutoActive(myToken)) return false;
                    if (isConfirmedFn()) {
                      logTg('xAuto ' + stepName + ' confirmed!', 'SUCCESS');
                      return true;
                    }
                    btn = findBtnFn();
                    if (!btn) {
                      await sleep(600);
                      continue;
                    }
                    await sleep(120);
                    tapTelegramButton(btn, attempt % 3 === 0);
                    await waitForMessageDelivery(4500, myToken);
                    for (let w = 0; w < 18; w++) {
                      if (!isXAutoActive(myToken)) return false;
                      await sleep(250);
                      if (isConfirmedFn()) {
                        logTg('xAuto ' + stepName + ' confirmed!', 'SUCCESS');
                        return true;
                      }
                    }
                  }
                  return false;
                }

                async function runXMasterMineCredsFlow(myToken) {
                  const mmxTerms = ['master mine income x', 'master mine', 'master_mine_income_1bot'];
                  logTg('xAuto: Opening @Master_MIne_Income_1BOT...', 'INFO');
                  const switched = await switchToBotChat('Master_MIne_Income_1BOT', mmxTerms, myToken, 'Master Mine Income X');
                  if (!switched || !(await waitForBotChatReady(mmxTerms, myToken, 'Master_MIne_Income_1BOT'))) {
                    setTimeout(() => { window.__tgLastXCycleId = -1; }, 1500);
                    return;
                  }

                  let inTasksSubmenu = false;
                  let cancelClickedOnce = false;
                  let tasksAttempts = 0;
                  let wrongChatStreak = 0;

                  // Navigate to Twitter Task; clear leftover active MMX task if needed (e.g. Cycle 2 / human check restart)
                  for (let i = 0; i < 45; i++) {
                    if (!isXAutoActive(myToken)) return;
                    if (!isActiveChatMatching(mmxTerms, 'Master_MIne_Income_1BOT')) {
                      wrongChatStreak++;
                      if (wrongChatStreak >= 3) {
                        wrongChatStreak = 0;
                        const reSwitched = await switchToBotChat('Master_MIne_Income_1BOT', mmxTerms, myToken, 'Master Mine Income X');
                        if (!reSwitched) {
                          setTimeout(() => { window.__tgLastXCycleId = -1; }, 1500);
                          return;
                        }
                      } else {
                        await sleep(250);
                        continue;
                      }
                    } else {
                      wrongChatStreak = 0;
                    }
                    ensureReplyKeyboardVisibleIfCollapsed();

                    // Only treat Twitter 2FA+Cook as already open if it's in the newest message (not Cycle 1 history)
                    const t2faBtn = findMmxTwitter2faCookButton(inTasksSubmenu ? 2 : 1);
                    if (t2faBtn) {
                      break;
                    }

                    const twitterTaskBtn = findMmxTwitterTaskButton(inTasksSubmenu ? 2 : 1);
                    if (twitterTaskBtn) {
                      inTasksSubmenu = true;
                      logTg('xAuto MMX: Twitter Task visible, clicking...', 'INFO');
                      tapTelegramButton(twitterTaskBtn, i % 3 === 2);
                      await waitForMessageDelivery(4000, myToken);
                      let got2faMenu = false;
                      for (let w = 0; w < 30; w++) {
                        if (!isXAutoActive(myToken)) return;
                        if (findMmxTwitter2faCookButton(2)) {
                          got2faMenu = true;
                          await sleep(250);
                          break;
                        }
                        await sleep(250);
                      }
                      if (got2faMenu) break;
                      continue;
                    }

                    const tasksBtn = findMmxTasksButton();
                    if (tasksBtn && (tasksAttempts < 3 || cancelClickedOnce)) {
                      tasksAttempts++;
                      logTg('xAuto MMX: Clicking Tasks...', 'INFO');
                      tapTelegramButton(tasksBtn, i % 3 === 2);
                      await waitForMessageDelivery(4000, myToken);
                      for (let w = 0; w < 28; w++) {
                        if (!isXAutoActive(myToken)) return;
                        if (findMmxTwitter2faCookButton(2) || findMmxTwitterTaskButton(2)) {
                          inTasksSubmenu = true;
                          break;
                        }
                        await sleep(250);
                      }
                      continue;
                    }

                    // If stuck on an old unfinished Set 2FA prompt without Tasks visible, cancel/back out first
                    if (!cancelClickedOnce && findMmx2faSetButton(2)) {
                      const resetBtn = findCancelButton() || findReturnToMainMenuButton() || findMmxBackButton();
                      if (resetBtn) {
                        cancelClickedOnce = true;
                        tasksAttempts = 0;
                        logTg('xAuto MMX: Clearing unfinished Set 2FA task before restart...', 'WARN');
                        tapTelegramButton(resetBtn, false);
                        await waitForMessageDelivery(4000, myToken);
                        await sleep(600);
                        continue;
                      }
                    }

                    // Click Cancel / Main menu / Back ONCE if Tasks is missing or didn't open submenu
                    if (!inTasksSubmenu && !cancelClickedOnce) {
                      const cancelBtn = findCancelButton();
                      if (cancelBtn) {
                        cancelClickedOnce = true;
                        tasksAttempts = 0;
                        logTg('xAuto MMX: Clicking Cancel before Tasks...', 'WARN');
                        tapTelegramButton(cancelBtn, false);
                        await waitForMessageDelivery(4000, myToken);
                        await sleep(600);
                        continue;
                      }
                      const menuOrBackBtn = findReturnToMainMenuButton() || findMmxBackButton();
                      if (menuOrBackBtn) {
                        cancelClickedOnce = true;
                        tasksAttempts = 0;
                        logTg('xAuto MMX: Returning from submenu via Back/Menu...', 'WARN');
                        tapTelegramButton(menuOrBackBtn, false);
                        await sleep(700);
                        continue;
                      }
                    }
                    await sleep(400);
                  }

                  if (!isXAutoActive(myToken)) return;

                  // Snapshot strictly BEFORE clicking Twitter 2FA+Cook so we NEVER read old Username/Password
                  const lastIncomingKeyBeforeCreds = getLastIncomingBubbleKey();
                  const oldCredMatches = getChatAreaText().match(/Username:\s*@?[A-Za-z0-9_.-]+/gi) || [];
                  const oldCredCount = oldCredMatches.length;

                  const clicked2faCook = await executeXStepWithVerify(
                    'Twitter 2FA+Cook',
                    () => isActiveChatMatching(mmxTerms, 'Master_MIne_Income_1BOT') ? findMmxTwitter2faCookButton(2) : null,
                    () => {
                      const freshBubbles = getIncomingBubblesAfterKey(lastIncomingKeyBeforeCreds);
                      for (const b of freshBubbles) {
                        if (parseXCredentialsFromText(b.innerText || b.textContent || '')) return true;
                      }
                      const curMatches = getChatAreaText().match(/Username:\s*@?[A-Za-z0-9_.-]+/gi) || [];
                      return curMatches.length > oldCredCount;
                    },
                    true,
                    myToken
                  );
                  if (!clicked2faCook || !isXAutoActive(myToken)) {
                    const cancelStuck = findCancelButton();
                    if (cancelStuck) {
                      tapTelegramButton(cancelStuck, false);
                      await sleep(500);
                    }
                    setTimeout(() => { window.__tgLastXCycleId = -1; }, 1500);
                    return;
                  }

                  // Extract strictly from newly arrived incoming bubbles after click
                  let captured = null;
                  for (let i = 0; i < 40; i++) {
                    if (!isXAutoActive(myToken)) return;
                    const freshBubbles = getIncomingBubblesAfterKey(lastIncomingKeyBeforeCreds);
                    for (let bIdx = freshBubbles.length - 1; bIdx >= 0; bIdx--) {
                      const c = parseXCredentialsFromText(freshBubbles[bIdx].innerText || freshBubbles[bIdx].textContent || '');
                      if (c) {
                        captured = c;
                        break;
                      }
                    }
                    if (captured) break;
                    await sleep(300);
                  }

                  if (!captured) {
                    logTg('xAuto MMX: Failed to capture fresh Username/Password.', 'ERROR');
                    const cancelStuck = findCancelButton();
                    if (cancelStuck) {
                      tapTelegramButton(cancelStuck, false);
                      await sleep(500);
                    }
                    setTimeout(() => { window.__tgLastXCycleId = -1; }, 1500);
                    return;
                  }

                  logTg('xAuto MMX captured @' + captured.username + ' -> Switching to Taksly Bot', 'SUCCESS');
                  if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onXCredentialsCaptured === 'function') {
                    window.AndroidTgBridge.onXCredentialsCaptured(captured.username, captured.password);
                  }
                  await sleep(300);
                  await runXTakslyEmailFlow(myToken);
                }

                async function runXTakslyEmailFlow(myToken) {
                  const takslyTerms = ['taksly', 'taskl1', 'taskl1_bot'];
                  logTg('xAuto: Switching to Taksly Bot...', 'INFO');
                  const switched = await switchToBotChat('Taskl1_bot', takslyTerms, myToken, 'Taksly');
                  if (!switched || !(await waitForBotChatReady(takslyTerms, myToken, 'Taskl1_bot'))) {
                    setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                    return;
                  }

                  // On Cycle 2 start, always ensure no active Cycle 1 Get-code / Get-extra-2FA task blocks Tasks
                  const hasActiveOldTask = () =>
                    !!findGetExtra2faCodeButton(2) || !!findSignupGetCodeButton(2);

                  const hasCookieOrTwitterMenu = () =>
                    isActiveChatMatching(takslyTerms, 'Taskl1_bot') &&
                    !hasActiveOldTask() &&
                    (!!findTakslyCookieCategoryButton(2) || !!findTakslyCreateTwitter2faButton(2) || !!findFinalStartButton(2));

                  if (!hasCookieOrTwitterMenu()) {
                    let cancelClicks = 0;
                    let tasksClicks = 0;
                    let menuReady = false;
                    let wrongChatStreak = 0;
                    for (let i = 0; i < 45; i++) {
                      if (!isXAutoActive(myToken)) return;
                      if (!isActiveChatMatching(takslyTerms, 'Taskl1_bot')) {
                        wrongChatStreak++;
                        if (wrongChatStreak >= 3) {
                          wrongChatStreak = 0;
                          const reSwitched = await switchToBotChat('Taskl1_bot', takslyTerms, myToken, 'Taksly');
                          if (!reSwitched) {
                            setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                            return;
                          }
                        } else {
                          await sleep(250);
                          continue;
                        }
                      } else {
                        wrongChatStreak = 0;
                      }
                      ensureReplyKeyboardVisibleIfCollapsed();

                      // Leftover active Cycle 1 task (e.g. Get code / Get extra 2FA code): cancel it FIRST!
                      if (hasActiveOldTask() && cancelClicks < 3) {
                        const resetBtn = findCancelButton() || findReturnToMainMenuButton();
                        if (resetBtn) {
                          cancelClicks++;
                          tasksClicks = 0;
                          logTg('xAuto Taksly: Cancelling previous Cycle task...', 'WARN');
                          tapTelegramButton(resetBtn, false);
                          await waitForMessageDelivery(4000, myToken);
                          await sleep(600);
                          continue;
                        }
                      }

                      if (hasCookieOrTwitterMenu()) {
                        menuReady = true;
                        break;
                      }

                      // Click Tasks and wait for Cookie ($0.0...) before touching Cancel
                      const tasksBtn = findTasksButton();
                      if (tasksBtn && tasksClicks < 3) {
                        tasksClicks++;
                        logTg('xAuto Taksly: Clicking Tasks...', 'INFO');
                        tapTelegramButton(tasksBtn, i % 3 === 2);
                        await waitForMessageDelivery(4000, myToken);
                        for (let w = 0; w < 22; w++) {
                          if (!isXAutoActive(myToken)) return;
                          if (hasCookieOrTwitterMenu()) {
                            menuReady = true;
                            break;
                          }
                          await sleep(250);
                        }
                        if (menuReady) break;
                        continue;
                      }

                      const menuBtn = findReturnToMainMenuButton();
                      if (menuBtn) {
                        logTg('xAuto Taksly: Returning to main menu...', 'INFO');
                        tapTelegramButton(menuBtn, false);
                        await waitForMessageDelivery(4000, myToken);
                        await sleep(500);
                        continue;
                      }

                      const incoming = getActiveIncomingBubbles();
                      const lastIncomingTxt = incoming.length > 0
                        ? (incoming[incoming.length - 1].innerText || incoming[incoming.length - 1].textContent || '')
                        : '';
                      const isSelectTaskPrompt = /please\s*select\s*a\s*task|select\s*a\s*task/i.test(lastIncomingTxt);
                      if (!isSelectTaskPrompt && cancelClicks < 3) {
                        const cancelBtn = findCancelButton();
                        if (cancelBtn) {
                          cancelClicks++;
                          tasksClicks = 0;
                          logTg('xAuto Taksly: Clicking Cancel...', 'WARN');
                          tapTelegramButton(cancelBtn, false);
                          await waitForMessageDelivery(4000, myToken);
                          await sleep(600);
                          continue;
                        }
                      }
                      await sleep(400);
                    }

                    if (!menuReady && !hasCookieOrTwitterMenu()) {
                      logTg('xAuto Taksly: Task menu not found.', 'ERROR');
                      setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                      return;
                    }
                  }

                  if (findTakslyCookieCategoryButton(2) && !findTakslyCreateTwitter2faButton(2) && !findFinalStartButton(2)) {
                    const stepCookieOk = await executeXStepWithVerify(
                      'Cookie ($0.0...) (Taksly)',
                      () => isActiveChatMatching(takslyTerms, 'Taskl1_bot') ? findTakslyCookieCategoryButton(2) : null,
                      () => isActiveChatMatching(takslyTerms, 'Taskl1_bot') && (!!findTakslyCreateTwitter2faButton(2) || !!findFinalStartButton(2)),
                      false,
                      myToken
                    );
                    if (!stepCookieOk || !isXAutoActive(myToken)) {
                      setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                      return;
                    }
                  }

                  if (findTakslyCreateTwitter2faButton(2) && !findFinalStartButton(2)) {
                    const stepCreateOk = await executeXStepWithVerify(
                      'Create Twitter(2FA)',
                      () => isActiveChatMatching(takslyTerms, 'Taskl1_bot') ? findTakslyCreateTwitter2faButton(2) : null,
                      () => isActiveChatMatching(takslyTerms, 'Taskl1_bot') && !!findFinalStartButton(2),
                      false,
                      myToken
                    );
                    if (!stepCreateOk || !isXAutoActive(myToken)) {
                      setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                      return;
                    }
                  }

                  // Snapshot BEFORE clicking Start so we NEVER reuse an old email
                  const lastIncomingKeyBeforeStart = getLastIncomingBubbleKey();
                  const emailsBefore = getAllEmailsOnScreen();
                  const lastEmailBefore = emailsBefore.length > 0 ? emailsBefore[emailsBefore.length - 1] : '';

                  const stepStartOk = await executeXStepWithVerify(
                    'Final Start (Taksly X)',
                    () => isActiveChatMatching(takslyTerms, 'Taskl1_bot') ? findFinalStartButton(2) : null,
                    () => {
                      if (!isActiveChatMatching(takslyTerms, 'Taskl1_bot')) return false;
                      const freshBubbles = getIncomingBubblesAfterKey(lastIncomingKeyBeforeStart);
                      for (const b of freshBubbles) {
                        if (parseEmailFromText(b.innerText || b.textContent || '')) return true;
                      }
                      const cur = getAllEmailsOnScreen();
                      const latest = cur.length > 0 ? cur[cur.length - 1] : '';
                      return !!latest && latest !== lastEmailBefore && cur.length > emailsBefore.length;
                    },
                    true,
                    myToken
                  );
                  if (!stepStartOk || !isXAutoActive(myToken)) {
                    setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                    return;
                  }

                  logTg('xAuto: Waiting for fresh Email after Start...', 'INFO');
                  for (let i = 0; i < 45; i++) {
                    if (!isXAutoActive(myToken)) return;
                    let latestEmail = '';
                    const freshBubbles = getIncomingBubblesAfterKey(lastIncomingKeyBeforeStart);
                    for (let bIdx = freshBubbles.length - 1; bIdx >= 0; bIdx--) {
                      const e = parseEmailFromText(freshBubbles[bIdx].innerText || freshBubbles[bIdx].textContent || '');
                      if (e) {
                        latestEmail = e;
                        break;
                      }
                    }
                    if (latestEmail) {
                      const st = readBridgeState();
                      const existingBlocked = Array.isArray(st.xBlockedOtps) ? st.xBlockedOtps : [];
                      const blockedSet = new Set([
                        ...existingBlocked,
                        ...getAllActiveIncomingOtpCodesX(),
                        ...extractSixDigitCodesFromText(getChatAreaText())
                      ]);
                      logTg('xAuto captured fresh Email: ' + latestEmail + ' -> Opening X mobile browser', 'SUCCESS');
                      if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onXEmailCaptured === 'function') {
                        window.AndroidTgBridge.onXEmailCaptured(latestEmail, JSON.stringify([...blockedSet]));
                      }
                      return;
                    }
                    await sleep(300);
                  }
                  setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                }

                async function runXTakslyXOtpFlow(isExtra2fa, myToken) {
                  const takslyTerms = ['taksly', 'taskl1', 'taskl1_bot'];
                  logTg(isExtra2fa ? 'xAuto: Switching to Taksly for extra 2FA OTP...' : 'xAuto: Switching to Taksly for X signup OTP...', 'INFO');
                  const switched = await switchToBotChat('Taskl1_bot', takslyTerms, myToken, 'Taksly');
                  if (!switched || !(await waitForBotChatReady(takslyTerms, myToken, 'Taskl1_bot'))) {
                    setTimeout(() => {
                      window.__tgLastXPhase = '';
                      window.__tgLastXRetryNonce = -1;
                    }, 1500);
                    return;
                  }

                  const st = readBridgeState();
                  const savedBlocked = Array.isArray(st.xBlockedOtps) ? st.xBlockedOtps : [];
                  const blockedOldCodes = new Set(
                    [
                      st.xSignupOtp,
                      st.xLastFilledSignupOtp,
                      st.x2faOtp,
                      st.xLastFilled2faOtp,
                      ...savedBlocked
                    ].filter(c => /^[0-9]{6}$/.test(String(c)))
                  );

                  const allOtpsBefore = getAllActiveIncomingOtpCodesX();
                  allOtpsBefore.forEach(c => blockedOldCodes.add(c));

                  if (window.AndroidTgBridge && typeof window.AndroidTgBridge.updateXBlockedOtps === 'function') {
                    window.AndroidTgBridge.updateXBlockedOtps(JSON.stringify([...blockedOldCodes]));
                  }

                  let lastIncomingKeyBeforeClick = getLastIncomingBubbleKey();
                  let snapshotBeforeClick = getChatSnapshotCount();
                  let codeCountBeforeClick = allOtpsBefore.length;

                  let codeBtn = null;
                  for (let i = 0; i < 30; i++) {
                    if (!isXAutoActive(myToken)) return;
                    codeBtn = isExtra2fa ? findGetExtra2faCodeButton() : findSignupGetCodeButton();
                    if (codeBtn && codeBtn.getClientRects().length > 0) break;
                    ensureReplyKeyboardVisibleIfCollapsed();
                    await sleep(600);
                  }

                  let clickedAt = Date.now();
                  if (codeBtn) {
                    const latestBeforeClick = getAllActiveIncomingOtpCodesX();
                    latestBeforeClick.forEach(c => blockedOldCodes.add(c));
                    if (window.AndroidTgBridge && typeof window.AndroidTgBridge.updateXBlockedOtps === 'function') {
                      window.AndroidTgBridge.updateXBlockedOtps(JSON.stringify([...blockedOldCodes]));
                    }
                    lastIncomingKeyBeforeClick = getLastIncomingBubbleKey();
                    snapshotBeforeClick = getChatSnapshotCount();
                    codeCountBeforeClick = latestBeforeClick.length;
                    await sleep(180);
                    clickedAt = Date.now();
                    logTg(isExtra2fa ? 'xAuto: Clicking Get extra 2FA code from email...' : 'xAuto: Clicking Get code...', 'SUCCESS');
                    tapTelegramButton(codeBtn, false);
                    await waitForMessageDelivery(6000, myToken);
                  } else {
                    logTg(isExtra2fa ? 'Get extra 2FA code button not found; listening...' : 'Get code button not found; listening...', 'WARN');
                  }

                  for (let attempt = 0; attempt < 110; attempt++) {
                    if (!isXAutoActive(myToken)) return;
                    if (Date.now() - clickedAt < 1400) {
                      await sleep(400);
                      continue;
                    }
                    if ((document.body.innerText || '').includes('Updating')) {
                      await sleep(800);
                      continue;
                    }

                    const freshBubbles = getIncomingBubblesAfterKey(lastIncomingKeyBeforeClick);
                    const freshBubbleCodes = [];
                    freshBubbles.forEach(b => {
                      extractXBubbleOtpCodes(b).forEach(c => freshBubbleCodes.push(c));
                    });

                    const freshFromNewBubbles = freshBubbleCodes.filter(c => !blockedOldCodes.has(c));
                    const currentSnapshot = getChatSnapshotCount();
                    const allCurrentCodes = getAllActiveIncomingOtpCodesX();
                    const chatChanged = currentSnapshot !== snapshotBeforeClick || freshBubbles.length > 0 || allCurrentCodes.length > codeCountBeforeClick;

                    let chosenOtp = freshFromNewBubbles.length > 0 ? freshFromNewBubbles[freshFromNewBubbles.length - 1] : null;
                    if (!chosenOtp && chatChanged) {
                      const fallbackFresh = allCurrentCodes.filter(c => !blockedOldCodes.has(c));
                      if (fallbackFresh.length > 0) chosenOtp = fallbackFresh[fallbackFresh.length - 1];
                    }

                    if (chosenOtp && chatChanged) {
                      blockedOldCodes.add(chosenOtp);
                      logTg((isExtra2fa ? 'Fresh 2FA OTP: ' : 'Fresh X Signup OTP: ') + chosenOtp, 'SUCCESS');
                      if (isExtra2fa) {
                        if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onX2faOtpCaptured === 'function') {
                          window.AndroidTgBridge.onX2faOtpCaptured(chosenOtp, JSON.stringify([...blockedOldCodes]));
                        }
                      } else {
                        if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onXSignupOtpCaptured === 'function') {
                          window.AndroidTgBridge.onXSignupOtpCaptured(chosenOtp, JSON.stringify([...blockedOldCodes]));
                        }
                      }
                      return;
                    }
                    await sleep(1400);
                  }
                  logTg('xAuto timeout waiting for fresh X OTP.', 'ERROR');
                }

                async function runXMasterMineCompletionFlow(key2fa, cookies, myToken) {
                  const mmxTerms = ['master mine income x', 'master mine', 'master_mine_income_1bot'];
                  logTg('xAuto: Returning to @Master_MIne_Income_1BOT for 2FA Set & cookies...', 'INFO');
                  const switched = await switchToBotChat('Master_MIne_Income_1BOT', mmxTerms, myToken, 'Master Mine Income X');
                  if (!switched || !(await waitForBotChatReady(mmxTerms, myToken, 'Master_MIne_Income_1BOT'))) {
                    setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                    return;
                  }

                  // Smart resume check: see where MMX currently is in case this is a retry
                  const recentBubbles = getActiveIncomingBubbles().slice(-2);
                  const recentMmxText = recentBubbles.map(b => b.innerText || b.textContent || '').join('\n');
                  const has2faSetBtnNow = !!findMmx2faSetButton(2);
                  const alreadyDoneVisible = !!findAccountCreationDoneButton();
                  const alreadyAskedCookies = !has2faSetBtnNow && /paste.*cookies|send.*cookies|enter.*cookies|provide.*cookies|twitter.*cookies|account\s*cookies/i.test(recentMmxText);
                  const alreadyAsked2faKey = !has2faSetBtnNow && /provide.*2fa|enter.*2fa|send.*2fa|paste.*2fa|2fa\s*key|2fa\s*secret|secret\s*key/i.test(recentMmxText);

                  if (!alreadyDoneVisible && !alreadyAskedCookies && !alreadyAsked2faKey) {
                    // Step 1: Click "Set 2FA" / "2FA Set"
                    const lastKeyBefore2faSet = getLastIncomingBubbleKey();
                    const step2faSetOk = await executeXStepWithVerify(
                      'Set 2FA button',
                      () => isActiveChatMatching(mmxTerms, 'Master_MIne_Income_1BOT') ? findMmx2faSetButton(2) : null,
                      () => {
                        if (!isActiveChatMatching(mmxTerms, 'Master_MIne_Income_1BOT')) return false;
                        const fresh = getIncomingBubblesAfterKey(lastKeyBefore2faSet);
                        return fresh.some(b => /provide.*2fa|enter.*2fa|send.*2fa|paste.*2fa|2fa\s*key|2fa\s*secret|secret\s*key/i.test(b.innerText || b.textContent || ''));
                      },
                      false,
                      myToken
                    );
                    if (!step2faSetOk || !isXAutoActive(myToken)) {
                      setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                      return;
                    }
                  }

                  if (!alreadyDoneVisible && !alreadyAskedCookies) {
                    // Step 2: Send 2FA key (XXXX XXXX XXXX XXXX)
                    const lastKeyBeforeSendingKey = getLastIncomingBubbleKey();
                    logTg('xAuto MMX: Sending 2FA key...', 'INFO');
                    const keySent = await sendTextRobustF2(key2fa, myToken);
                    if (!keySent || !isXAutoActive(myToken)) {
                      logTg('xAuto MMX: Failed sending 2FA key.', 'ERROR');
                      setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                      return;
                    }

                    // Wait for bot reply asking to paste Twitter account cookies
                    let readyForCookies = false;
                    for (let w = 0; w < 90; w++) {
                      if (!isXAutoActive(myToken)) return;
                      const fresh = getIncomingBubblesAfterKey(lastKeyBeforeSendingKey);
                      if (fresh.some(b => /paste.*cookies|send.*cookies|enter.*cookies|provide.*cookies|twitter.*cookies|account\s*cookies|\bcookies\b/i.test(b.innerText || b.textContent || ''))) {
                        readyForCookies = true;
                        break;
                      }
                      await sleep(400);
                    }
                    if (!readyForCookies || !isXAutoActive(myToken)) {
                      logTg('xAuto MMX: Timed out waiting for cookie prompt.', 'ERROR');
                      setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                      return;
                    }
                  }

                  if (!alreadyDoneVisible) {
                    // Step 3: Send X cookies
                    await sleep(250);
                    logTg('xAuto MMX: Sending X cookies...', 'INFO');
                    const cookiesSent = await sendTextRobustF2(cookies, myToken);
                    if (!cookiesSent || !isXAutoActive(myToken)) {
                      logTg('xAuto MMX: Failed sending cookies.', 'ERROR');
                      setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                      return;
                    }
                  }

                  // Step 4: Wait for "Account Creation Done" button & click it
                  let doneBtn = null;
                  for (let i = 0; i < 120; i++) {
                    if (!isXAutoActive(myToken)) return;
                    doneBtn = findAccountCreationDoneButton(1);
                    if (doneBtn) break;
                    await sleep(350);
                  }
                  if (!doneBtn || !isXAutoActive(myToken)) {
                    logTg('xAuto MMX: Account Creation Done button not found.', 'ERROR');
                    setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                    return;
                  }

                  const incomingBeforeDone = getActiveIncomingBubbles();
                  const initialIncomingCount = incomingBeforeDone.length;
                  const initialLastIncomingText = initialIncomingCount > 0
                    ? (incomingBeforeDone[initialIncomingCount - 1].innerText || incomingBeforeDone[initialIncomingCount - 1].textContent || '').replace(/\s+/g, ' ').trim()
                    : '';
                  const hadTasksBeforeDone = !!findMmxTasksButton();
                  const lastKeyBeforeDone = getLastIncomingBubbleKey();
                  const initialOutCount = countOutgoingBubblesInActiveChat();

                  logTg('xAuto MMX: Clicking Account Creation Done...', 'SUCCESS');
                  tapTelegramButton(doneBtn, false);

                  let doneConfirmed = false;
                  let retriedDone = false;
                  for (let w = 0; w < 180; w++) {
                    if (!isXAutoActive(myToken)) return;
                    await sleep(450);

                    const freshAfterDone = getIncomingBubblesAfterKey(lastKeyBeforeDone);
                    const hasNewConfirmation = freshAfterDone.some(b => {
                      const t = (b.innerText || b.textContent || '').replace(/\s+/g, ' ').trim();
                      return t.length > 0 && !/paste.*cookies|account\s*cookies/i.test(t);
                    });
                    const incomingNow = getActiveIncomingBubbles();
                    const lastIncomingNow = incomingNow.length > 0
                      ? (incomingNow[incomingNow.length - 1].innerText || incomingNow[incomingNow.length - 1].textContent || '').replace(/\s+/g, ' ').trim()
                      : '';
                    const hasModifiedReply = lastIncomingNow.length > 0 && lastIncomingNow !== initialLastIncomingText;
                    const tasksJustAppeared = !hadTasksBeforeDone && !!findMmxTasksButton();
                    if (hasNewConfirmation || incomingNow.length > initialIncomingCount || hasModifiedReply || tasksJustAppeared) {
                      doneConfirmed = true;
                      logTg('xAuto MMX: Account Creation Done confirmed! Restarting loop...', 'SUCCESS');
                      break;
                    }
                    if (!retriedDone && w === 16 && countOutgoingBubblesInActiveChat() === initialOutCount) {
                      const retryBtn = findAccountCreationDoneButton();
                      if (retryBtn) {
                        retriedDone = true;
                        tapTelegramButton(retryBtn, true);
                      }
                    }
                  }

                  if (!doneConfirmed) {
                    logTg('xAuto MMX: Timed out waiting for Account Creation Done reply.', 'WARN');
                    setTimeout(() => { window.__tgLastXPhase = ''; }, 1500);
                    return;
                  }

                  if (window.AndroidTgBridge && typeof window.AndroidTgBridge.onXCompletedConfirmed === 'function') {
                    window.AndroidTgBridge.onXCompletedConfirmed();
                  }
                  window.__tgLastXPhase = '';
                  window.__tgLastXRetryNonce = -1;
                  lastPhaseHandled = '';
                  lastHashHandled = '';
                  readBridgeState();
                  setTimeout(() => {
                    if (isXAutoActive() && typeof window.__tgCheckAndDispatch === 'function') {
                      window.__tgCheckAndDispatch();
                    }
                  }, 450);
                }

                let lastPhaseHandled = '';
                let lastHashHandled = '';

                window.__tgForceStartChain = async function() {
                  const st = readBridgeState();
                  if (!st.autoEnabled && !st.xAutoEnabled) return;
                  window.__tgRunToken++;
                  window.__tgBusy = false;
                  window.__tgLastCycleId = -1;
                  window.__tgLastXCycleId = -1;
                  window.__tgLastXRetryNonce = -1;
                  window.__tgLastXPhase = '';
                  lastPhaseHandled = '';
                  lastHashHandled = '';
                  window.__tgCheckAndDispatch();
                };

                window.__tgCheckAndDispatch = async function() {
                  const st = readBridgeState();
                  if (!st.autoEnabled && !st.xAutoEnabled) return;

                  if (st.xAutoEnabled) {
                    const xPhase = st.xPhase || 'IDLE';
                    const xCid = typeof st.xCycleId === 'number' ? st.xCycleId : 0;
                    const xRetry = typeof st.x2faOtpRetryNonce === 'number' ? st.x2faOtpRetryNonce : 0;

                    if (window.__tgBusy && (
                        (xPhase === 'WAIT_MMX_CREDS' && xCid !== window.__tgLastXCycleId) ||
                        (xPhase === 'NEED_X_SIGNUP_OTP' && window.__tgLastXPhase !== 'NEED_X_SIGNUP_OTP') ||
                        (xPhase === 'NEED_X_2FA_OTP' && (xRetry !== window.__tgLastXRetryNonce || window.__tgLastXPhase !== 'NEED_X_2FA_OTP')) ||
                        (xPhase === 'SEND_MMX_2FA_AND_COOKIES' && window.__tgLastXPhase !== 'SEND_MMX_2FA_AND_COOKIES')
                    )) {
                      window.__tgRunToken++;
                      window.__tgBusy = false;
                    }
                    if (window.__tgBusy) return;

                    if (xPhase === 'SEND_MMX_2FA_AND_COOKIES' && st.x2faKey && st.xCookies) {
                      window.__tgLastXPhase = xPhase;
                      window.__tgBusy = true;
                      const myToken = ++window.__tgRunToken;
                      window.__tgActiveToken = myToken;
                      try {
                        await runXMasterMineCompletionFlow(st.x2faKey, st.xCookies, myToken);
                      } finally {
                        if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                      }
                      return;
                    }

                    if (xPhase === 'NEED_X_2FA_OTP') {
                      window.__tgLastXRetryNonce = xRetry;
                      window.__tgLastXPhase = xPhase;
                      window.__tgBusy = true;
                      const myToken = ++window.__tgRunToken;
                      window.__tgActiveToken = myToken;
                      try {
                        await runXTakslyXOtpFlow(true, myToken);
                      } finally {
                        if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                      }
                      return;
                    }

                    if (xPhase === 'NEED_X_SIGNUP_OTP') {
                      window.__tgLastXPhase = xPhase;
                      window.__tgBusy = true;
                      const myToken = ++window.__tgRunToken;
                      window.__tgActiveToken = myToken;
                      try {
                        await runXTakslyXOtpFlow(false, myToken);
                      } finally {
                        if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                      }
                      return;
                    }

                    if (xPhase === 'WAIT_TAKSLY_EMAIL' && st.xUsername && st.xPassword && !st.xEmail) {
                      window.__tgLastXPhase = xPhase;
                      window.__tgBusy = true;
                      const myToken = ++window.__tgRunToken;
                      window.__tgActiveToken = myToken;
                      try {
                        await runXTakslyEmailFlow(myToken);
                      } finally {
                        if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                      }
                      return;
                    }

                    if (xPhase === 'WAIT_MMX_CREDS' && xCid !== window.__tgLastXCycleId) {
                      window.__tgLastXCycleId = xCid;
                      window.__tgLastXPhase = xPhase;
                      window.__tgBusy = true;
                      const myToken = ++window.__tgRunToken;
                      window.__tgActiveToken = myToken;
                      try {
                        await runXMasterMineCredsFlow(myToken);
                      } finally {
                        if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                      }
                      return;
                    }
                    return;
                  }

                  if (!st.autoEnabled) return;

                  const hash = (location.hash || '').toLowerCase();
                  const phase = st.phase || 'IDLE';
                  const cid = typeof st.cycleId === 'number' ? st.cycleId : 0;

                  if (phase === 'RUNNING_TASKL1' && cid !== window.__tgLastCycleId && window.__tgBusy) {
                    window.__tgRunToken++;
                    window.__tgBusy = false;
                  }
                  if (window.__tgBusy) return;

                  // 1. Cookie submission takes highest priority
                  if (phase === 'SEND_COOKIES' && st.capturedCookies) {
                    window.__tgBusy = true;
                    const myToken = ++window.__tgRunToken;
                    window.__tgActiveToken = myToken;
                    try {
                      await runCookieSenderFlow(st.capturedCookies, myToken);
                    } finally {
                      if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                    }
                    return;
                  }

                  // 2. OTP request takes next priority
                  if (phase === 'NEED_OTP') {
                    window.__tgBusy = true;
                    const myToken = ++window.__tgRunToken;
                    window.__tgActiveToken = myToken;
                    try {
                      await runPayGoOtpFlow(myToken);
                    } finally {
                      if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                    }
                    return;
                  }

                  // 3. Running Taskl1 chain (explicitly started, reset after human check, or auto-looping on Taskl1_bot)
                  if ((phase === 'RUNNING_TASKL1' && cid !== window.__tgLastCycleId) || (phase === 'IDLE' && hash.includes('taskl1_bot') && lastHashHandled !== hash)) {
                    window.__tgLastCycleId = cid;
                    lastHashHandled = hash;
                    lastPhaseHandled = phase;
                    window.__tgBusy = true;
                    const myToken = ++window.__tgRunToken;
                    window.__tgActiveToken = myToken;
                    try {
                      await runTaskL1Flow(myToken);
                    } finally {
                      if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                    }
                    return;
                  }

                  // 4. Running PayGo email capture if user/state is already in RUNNING_PAYGO
                  if (phase === 'RUNNING_PAYGO' && st.igUser && !st.igEmail && lastPhaseHandled !== phase) {
                    lastPhaseHandled = phase;
                    window.__tgBusy = true;
                    const myToken = ++window.__tgRunToken;
                    window.__tgActiveToken = myToken;
                    try {
                      await runPayGoeasyFlow(myToken);
                    } finally {
                      if (window.__tgActiveToken === myToken) window.__tgBusy = false;
                    }
                  }
                };

                window.addEventListener('hashchange', () => {
                  setTimeout(() => { window.__tgCheckAndDispatch(); }, 600);
                });

                setInterval(() => {
                  window.__tgCheckAndDispatch();
                }, 1200);

                setTimeout(() => {
                  window.__tgCheckAndDispatch();
                }, 1500);
              } catch (_) {}
            })();
        """.trimIndent()
    }
}

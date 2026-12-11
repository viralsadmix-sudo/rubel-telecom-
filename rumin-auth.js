/* Rumin AI web sign-in gate. Google OAuth uses Appwrite; no passwords are collected here. */
(() => {
  const ENDPOINT = "https://nyc.cloud.appwrite.io/v1";
  const PROJECT = "6aceec5b0017856576f7";
  const client = new Appwrite.Client().setEndpoint(ENDPOINT).setProject(PROJECT);
  const account = new Appwrite.Account(client);

  const style = document.createElement("style");
  style.textContent = `
    .rumin-auth{max-width:1180px;margin:14px auto 0;padding:0 18px}
    .rumin-auth-inner{display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;padding:14px 17px;border:1px solid #16845f;border-radius:16px;background:linear-gradient(120deg,#06271c,#04150f);color:#dffff1}
    .rumin-auth-copy{min-width:180px}.rumin-auth-copy b{display:block;color:#9dffd5}.rumin-auth-copy small{color:#a6cbb9}
    .rumin-auth button{border:1px solid #00efa4;border-radius:99px;padding:10px 16px;background:linear-gradient(110deg,#00c980,#00f0a4);color:#002a1d;font-weight:800;cursor:pointer}
    .rumin-auth button.secondary{background:#09251a;color:#dffff1;border-color:#28784f}
    .rumin-auth [hidden]{display:none!important}
    .rumin-locked{opacity:.42!important;pointer-events:none!important;filter:grayscale(.35)}
    .rumin-lock-note{margin:10px 0;color:#ffcf8c;font-size:13px;text-align:center}
  `;
  document.head.appendChild(style);

  const bar = document.createElement("section");
  bar.className = "rumin-auth";
  bar.innerHTML = `<div class="rumin-auth-inner">
    <div class="rumin-auth-copy"><b id="ruminAuthTitle">🔐 Rumin AI ব্যবহার করতে Google দিয়ে লগইন করুন</b>
    <small id="ruminAuthSub">লগইন ছাড়া AI চ্যাট ও ভয়েস চালু হবে না।</small></div>
    <div><button id="ruminGoogleLogin" type="button">Google দিয়ে লগইন</button>
    <button id="ruminLogout" class="secondary" type="button" hidden>লগআউট</button></div>
  </div><p id="ruminAuthStatus" class="rumin-lock-note" role="status"></p>`;
  const main = document.querySelector("main");
  if (main) main.parentNode.insertBefore(bar, main);

  const question = document.getElementById("question");
  const send = document.getElementById("send");
  const voice = document.getElementById("voiceToggle");
  const stop = document.getElementById("stopVoice");
  let signedIn = false;
  let currentUser = null;

  function setGate(allowed) {
    signedIn = allowed;
    [question, send, voice, stop].filter(Boolean).forEach(el => {
      el.disabled = !allowed && el.id !== "stopVoice";
      el.classList.toggle("rumin-locked", !allowed);
      if (!allowed) el.setAttribute("aria-disabled", "true");
      else el.removeAttribute("aria-disabled");
    });
    document.querySelectorAll(".composer,.voicebox").forEach(el => el.classList.toggle("rumin-locked", !allowed));
    document.getElementById("ruminGoogleLogin").hidden = allowed;
    document.getElementById("ruminLogout").hidden = !allowed;
    document.getElementById("ruminAuthTitle").textContent = allowed
      ? "✅ স্বাগতম, " + (currentUser?.name || "Rumin AI ব্যবহারকারী")
      : "🔐 Rumin AI ব্যবহার করতে Google দিয়ে লগইন করুন";
    document.getElementById("ruminAuthSub").textContent = allowed
      ? "আপনি লগইন করেছেন। এখন চ্যাট ও ভয়েস ব্যবহার করতে পারবেন।"
      : "লগইন ছাড়া AI চ্যাট ও ভয়েস চালু হবে না।";
    document.getElementById("ruminAuthStatus").textContent = allowed
      ? (currentUser?.email || "")
      : "APK ডাউনলোড ও কাস্টমার ফাইল জমা ওয়েবসাইটে আগের মতো খোলা থাকবে।";
    if (question) question.placeholder = allowed ? "আপনার কথা লিখুন…" : "আগে Google দিয়ে লগইন করুন…";
  }

  document.getElementById("ruminGoogleLogin").addEventListener("click", async () => {
    try {
      document.getElementById("ruminAuthStatus").textContent = "Google লগইন পেজ খোলা হচ্ছে…";
      await account.createOAuth2Session({
        provider: Appwrite.OAuthProvider.Google,
        success: window.location.href.split("?")[0].split("#")[0],
        failure: window.location.href.split("?")[0].split("#")[0]
      });
    } catch (err) {
      document.getElementById("ruminAuthStatus").textContent = "লগইন শুরু করা যায়নি: " + (err.message || err);
    }
  });

  document.getElementById("ruminLogout").addEventListener("click", async () => {
    try {
      await account.deleteSession({ sessionId: "current" });
      currentUser = null;
      setGate(false);
    } catch (err) {
      document.getElementById("ruminAuthStatus").textContent = "লগআউট করা যায়নি: " + (err.message || err);
    }
  });

  setGate(false);
  account.get().then(user => {
    currentUser = user;
    setGate(true);
  }).catch(() => setGate(false));

  // Defensive event guards: no chat request or microphone activation while signed out.
  if (send) send.addEventListener("click", e => {
    if (!signedIn) { e.stopImmediatePropagation(); e.preventDefault(); }
  }, true);
  if (question) question.addEventListener("keydown", e => {
    if (!signedIn && e.key === "Enter") { e.preventDefault(); e.stopImmediatePropagation(); }
  }, true);
  if (voice) voice.addEventListener("click", e => {
    if (!signedIn) { e.stopImmediatePropagation(); e.preventDefault(); }
  }, true);
})();
import { useMemo, useState } from 'react';
import { ArrowDown, ArrowRight, Check, ChevronDown, Copy, DoorOpen, Globe2, Menu, ShieldCheck, Sparkles, X } from 'lucide-react';

type Language = 'en' | 'yo' | 'ha' | 'ig';

const copy = {
  en: {
    navHow: 'How it works', navAbout: 'The idea', navFaq: 'FAQ', enter: 'Enter the experience',
    eyebrow: 'THE INTERNET’S MOST UNNECESSARY EXPERIENCE',
    headline: 'You came this far.\nFor absolutely nothing.',
    sub: 'A mysterious Nigerian digital experience. Pay, enter and discover absolutely nothing.',
    priceLabel: 'ONE-TIME ENTRY', cta: 'See how it works', note: 'No subscription. No card. No hidden prize.',
    absurd: '₦1,000', absurdSub: 'That is the whole plot.',
    howTitle: 'Three steps. Zero outcomes.', step1: 'Pay once', desc1: 'A one-time ₦1,000 entry. No monthly charges. Ever.',
    step2: 'Get verified', desc2: 'A real transfer is checked before access is granted.',
    step3: 'Enter nothing', desc3: 'Walk into a beautifully empty digital room. That’s it.',
    roomTag: 'LIVE FROM NOWHERE', roomTitle: 'The room is ready.', roomSub: 'The room contains exactly what we promised: nothing.',
    roomButton: 'Preview the emptiness', aboutTitle: 'Why does this exist?', aboutText: 'Because the internet has enough noise already. NA JUST 1K is a tiny experiment in curiosity, humour and doing something completely unnecessary — with the joke fully disclosed before you pay.',
    transparent: 'No prizes. No investment. No physical goods. No financial returns. You are paying only for access to an intentionally empty digital experience.',
    faqTitle: 'Questions people will definitely ask.',
    q1: 'What do I receive?', a1: 'Access to an intentionally empty virtual room. There are no hidden rewards, products or prizes.',
    q2: 'Is this a subscription?', a2: 'No. The proposed entry is a one-time payment only. There are no recurring deductions.',
    q3: 'Can I pay from any bank?', a3: 'The planned method is a Nigerian bank transfer to the displayed OPay account. Your bank app can be any supported Nigerian bank or fintech.',
    q4: 'When do I get access?', a4: 'Only after the actual incoming transfer has been checked and approved. A screenshot alone is not proof of payment.',
    q5: 'Can I get a refund?', a5: 'The final refund and access conditions must be published before payments are enabled. Do not transfer while those terms are being finalised.',
    footerLine: 'Pay. Enter. Collect Nothing.', footerSmall: 'A joke with the terms written in plain sight.',
    payTitle: 'The entry desk', payText: 'The payment flow is being prepared. Real payments are not being accepted on this preview.',
    account: 'OPay receiving account', accountName: 'Account name', accountNameValue: 'Confirm in OPay before launch',
    minimum: 'Minimum entry', daily: 'Daily collection ceiling', transfer: 'Bank transfer only',
    coming: 'Secure payment verification is not connected yet.', close: 'Close', copied: 'Copied',
    roomEmpty: 'Nothing dey here.', roomCaption: 'You have successfully arrived at nowhere.',
    language: 'Language', menu: 'Menu'
  },
  yo: {
    navHow: 'Bí ó ṣe ń ṣiṣẹ́', navAbout: 'Èrò náà', navFaq: 'Ìbéèrè', enter: 'Wọlé sí ìrírí náà',
    eyebrow: 'ÌRÍRÍ TÍ KÒ PỌ̀N JÙ LÓRÍ ÍŃTÁNẸ́Ẹ̀TÌ',
    headline: 'O ti dé títí débí.\nFún ohun tí kò sí rárá.',
    sub: 'Ìrírí ayélujára ará Nàìjíríà tó ní àṣírí. Sanwó, wọlé, kí o sì rí pé kò sí nǹkan rárá.',
    priceLabel: 'OWÓ ÌWỌLÉ ÌGBÀ KAN', cta: 'Wo bí ó ṣe ń ṣiṣẹ́', note: 'Kò sí subscription. Kò sí káàdì. Kò sí ẹ̀bùn àṣírí.',
    absurd: '₦1,000', absurdSub: 'Ìtàn náà nìyẹn.',
    howTitle: 'Ìgbésẹ̀ mẹ́ta. Kò sí èsì kankan.', step1: 'Sanwó lẹ́ẹ̀kan', desc1: 'Owó ìwọlé ₦1,000 lẹ́ẹ̀kan ṣoṣo. Kò sí owó oṣooṣù.',
    step2: 'Jẹ́rìí sí ìsanwó', desc2: 'A ó ṣàyẹ̀wò ìgbéwọlé gidi kí a tó fún ọ ní ààyè.',
    step3: 'Wọ inú òfo', desc3: 'Wọ inú yàrá ayélujára tó ṣófo dáadáa. Ó parí.',
    roomTag: 'LÁTI IBIKÍBI', roomTitle: 'Yàrá náà ti ṣetán.', roomSub: 'Ohun tó wà níbẹ̀ gan-an ni a ṣèlérí: kò sí nǹkan.',
    roomButton: 'Wo òfo náà', aboutTitle: 'Kí ló dé tí èyí fi wà?', aboutText: 'Nítorí ariwo ti pọ̀ lórí íńtánẹ́ẹ̀tì. NA JUST 1K jẹ́ àdánwò kékeré nípa ìfẹ́ láti mọ̀, eré àti ṣíṣe ohun tí kò pọndandan — a sì sọ gbogbo òtítọ́ kí o tó sanwó.',
    transparent: 'Kò sí ẹ̀bùn. Kò sí ìdókòwò. Kò sí ọjà. Kò sí èrè owó. Owó rẹ̀ jẹ́ fún ààyè sí ìrírí òfo yìí nìkan.',
    faqTitle: 'Àwọn ìbéèrè tí gbogbo ènìyàn yóò béèrè.',
    q1: 'Kí ni mo máa rí gbà?', a1: 'Ààyè sí yàrá ayélujára tí kò ní nǹkan. Kò sí ẹ̀bùn tàbí ọjà àṣírí.',
    q2: 'Ṣé subscription ni?', a2: 'Rárá. Ìsanwó ìwọlé jẹ́ ẹ̀ẹ̀kan ṣoṣo. Kò sí ìyọkúrò owó léraléra.',
    q3: 'Ṣé mo lè sanwó láti báńkì èyíkéyìí?', a3: 'Ọ̀nà tí a pète ni ìgbéwọlé báńkì sí àkáǹtì OPay. O lè lo báńkì tàbí fintech tó bá yẹ.',
    q4: 'Ìgbà wo ni màá wọlé?', a4: 'Lẹ́yìn tí a bá ṣàyẹ̀wò tí a sì fọwọ́sí owó tó wọlé gan-an.',
    q5: 'Ṣé mo lè gba owó mi padà?', a5: 'A gbọ́dọ̀ tẹ̀jáde òfin ìpadà owó kí a tó bẹ̀rẹ̀ sí í gba owó. Má ṣe gbé owó ránṣẹ́ nígbà tí a ṣì ń parí àwọn òfin.',
    footerLine: 'Sanwó. Wọlé. Kó ohunkóhun.', footerSmall: 'Eré tí a sọ òtítọ́ rẹ̀ kedere.',
    payTitle: 'Ibi ìwọlé', payText: 'A ń pèsè ọ̀nà ìsanwó. A kò tíì gba owó gidi lórí àyẹ̀wò yìí.',
    account: 'Àkáǹtì OPay', accountName: 'Orúkọ àkáǹtì', accountNameValue: 'Jẹ́rìí rẹ̀ lórí OPay kí a tó bẹ̀rẹ̀',
    minimum: 'Owó tó kéré jù', daily: 'Ààlà owó ojoojúmọ́', transfer: 'Ìgbéwọlé báńkì nìkan',
    coming: 'A kò tíì so ètò ìjẹ́rìí ìsanwó tó ní ààbò pọ̀.', close: 'Pa', copied: 'A ti daakọ',
    roomEmpty: 'Kò sí nǹkan níbí.', roomCaption: 'O ti dé ibi tí kò sí.',
    language: 'Èdè', menu: 'Àkójọ'
  },
  ha: {
    navHow: 'Yadda yake aiki', navAbout: 'Manufar', navFaq: 'Tambayoyi', enter: 'Shiga wannan kwarewa',
    eyebrow: 'ABIN DA BA A BUƘATA A INTANET',
    headline: 'Ka zo har nan.\nDon babu komai.',
    sub: 'Wata kwarewa mai ban mamaki daga Najeriya. Biya, shiga, ka gano babu komai.',
    priceLabel: 'KUƊIN SHIGA SAU ƊAYA', cta: 'Duba yadda yake aiki', note: 'Babu biyan wata-wata. Babu kati. Babu kyautar ɓoye.',
    absurd: '₦1,000', absurdSub: 'Shi ke nan labarin.',
    howTitle: 'Matakai uku. Babu sakamako.', step1: 'Biya sau ɗaya', desc1: 'Kuɗin shiga ₦1,000 sau ɗaya. Babu kuɗin wata-wata.',
    step2: 'A tabbatar', desc2: 'Za a bincika kuɗin da ya shigo kafin a ba da dama.',
    step3: 'Shiga babu komai', desc3: 'Shiga ɗaki na yanar gizo mai kyau amma babu komai.',
    roomTag: 'DAGA BABBAN BANTU', roomTitle: 'Ɗakin ya shirya.', roomSub: 'Akwai ainihin abin da muka yi alkawari: babu komai.',
    roomButton: 'Duba babu komai', aboutTitle: 'Me ya sa aka ƙirƙiri wannan?', aboutText: 'Domin intanet ya riga ya cika da hayaniya. NA JUST 1K ƙaramin gwaji ne na son sani da raha — an bayyana komai kafin ka biya.',
    transparent: 'Babu kyauta. Babu zuba jari. Babu kaya. Babu ribar kuɗi. Kana biyan damar shiga ɗakin da babu komai kawai.',
    faqTitle: 'Tambayoyin da mutane za su yi.',
    q1: 'Me zan samu?', a1: 'Damar shiga ɗakin yanar gizo da babu komai. Babu kyaututtuka ko kaya na ɓoye.',
    q2: 'Biyan wata-wata ne?', a2: 'A’a. Biyan shiga sau ɗaya ne kawai. Babu cire kuɗi akai-akai.',
    q3: 'Zan iya biya daga kowane banki?', a3: 'An shirya karɓar kuɗin banki zuwa asusun OPay. Za ka iya amfani da banki ko fintech da aka amince da shi.',
    q4: 'Yaushe zan samu damar shiga?', a4: 'Bayan an bincika kuma an amince da kuɗin da ya shigo da gaske.',
    q5: 'Zan iya karɓar kuɗina?', a5: 'Dole ne a wallafa sharuddan mayar da kuɗi kafin fara karɓar kuɗi. Kada ka tura kuɗi yanzu.',
    footerLine: 'Biya. Shiga. Ba ka samu komai ba.', footerSmall: 'Wasa ne, kuma an faɗi gaskiya tun farko.',
    payTitle: 'Wurin shiga', payText: 'Ana shirya tsarin biyan kuɗi. Ba a karɓar kuɗi na gaske a wannan samfuri.',
    account: 'Asusun OPay', accountName: 'Sunan asusu', accountNameValue: 'A tabbatar a OPay kafin ƙaddamarwa',
    minimum: 'Mafi ƙarancin kuɗi', daily: 'Iyakar kuɗin yau', transfer: 'Canja wurin banki kawai',
    coming: 'Ba a haɗa ingantaccen tsarin tabbatar da biyan kuɗi ba.', close: 'Rufe', copied: 'An kwafa',
    roomEmpty: 'Babu komai a nan.', roomCaption: 'Ka isa inda babu komai.',
    language: 'Harshe', menu: 'Menu'
  },
  ig: {
    navHow: 'Otu o si arụ ọrụ', navAbout: 'Echiche ahụ', navFaq: 'Ajụjụ', enter: 'Banye n’ahụmahụ a',
    eyebrow: 'AHỤMAHỤE NA-ENYEGEGHỊ INTERNET IHE',
    headline: 'I rutela ebe a.\nMaka ihe na-adịghị.',
    sub: 'Ahụmahụ dijitalụ Naịjirịa dị omimi. Kwụọ ụgwọ, banye, chọpụta na ọ dịghị ihe ọ bụla.',
    priceLabel: 'Ụgwọ MBATA OTU UGBO', cta: 'Lee otú o si arụ ọrụ', note: 'Enweghị ndenye aha. Enweghị kaadị. Enweghị onyinye zoro ezo.',
    absurd: '₦1,000', absurdSub: 'Nke ahụ bụ akụkọ ahụ dum.',
    howTitle: 'Nzọụkwụ atọ. Enweghị ihe ga-esi na ya pụta.', step1: 'Kwụọ otu ugboro', desc1: 'Ụgwọ mbata ₦1,000 otu ugboro. Enweghị ụgwọ kwa ọnwa.',
    step2: 'Kwenye ụgwọ', desc2: 'A ga-enyocha ezigbo ego batara tupu e nye ohere.',
    step3: 'Banye n’ihe efu', desc3: 'Banye n’ime ụlọ dijitalụ mara mma nke tọgbọ chakoo. Ọ bụ ya.',
    roomTag: 'SITE N’ENWEGHỊ EBE', roomTitle: 'Ụlọ ahụ adịla njikere.', roomSub: 'Ihe dị n’ime ya bụ kpọmkwem ihe anyị kwere nkwa: ọ dịghị ihe.',
    roomButton: 'Lee ihe efu', aboutTitle: 'Gịnị mere nke a ji dị?', aboutText: 'N’ihi na mkpọtụ ezuola na ịntanetị. NA JUST 1K bụ obere nnwale gbasara ọchịchọ ịmata ihe na ọchị — anyị na-akọwa ihe niile tupu ịkwụ ụgwọ.',
    transparent: 'Enweghị onyinye. Enweghị itinye ego. Enweghị ngwongwo. Enweghị uru ego. Ị na-akwụ naanị maka ohere ịbanye n’ime ụlọ dijitalụ tọgbọ chakoo.',
    faqTitle: 'Ajụjụ ndị mmadụ ga-ajụ.',
    q1: 'Gịnị ka m ga-enweta?', a1: 'Ohere ịbanye n’ime ụlọ dijitalụ tọgbọ chakoo. Enweghị onyinye ma ọ bụ ngwongwo zoro ezo.',
    q2: 'Ọ bụ ndenye aha kwa ọnwa?', a2: 'Mba. Ọ bụ ụgwọ otu ugboro naanị. Enweghị iwepụ ego ugboro ugboro.',
    q3: 'Enwere m ike isi na ụlọ akụ ọ bụla kwụọ?', a3: 'Atụmatụ bụ ịnyefe ego ụlọ akụ na akaụntụ OPay. Ị nwere ike iji ụlọ akụ ma ọ bụ fintech akwadoro.',
    q4: 'Kedu mgbe m ga-abanye?', a4: 'Mgbe enyochachara ma kwado ezigbo ego batara.',
    q5: 'Enwere m ike ịnata nkwụghachi?', a5: 'A ga-ebipụta iwu nkwụghachi na ọnọdụ ohere tupu ịmalite ịnakọta ego. Ezipụla ego ugbu a.',
    footerLine: 'Kwụọ. Banye. Enwetaghị ihe ọ bụla.', footerSmall: 'Egwuregwu, ma eziokwu doro anya.',
    payTitle: 'Ebe mbata', payText: 'A na-akwadebe usoro ịkwụ ụgwọ. Anaghị anabata ezigbo ego na nlele a.',
    account: 'Akaụntụ OPay', accountName: 'Aha akaụntụ', accountNameValue: 'Kwenye na OPay tupu mmalite',
    minimum: 'Ụgwọ kacha nta', daily: 'Oke ego kwa ụbọchị', transfer: 'Nnyefe ụlọ akụ naanị',
    coming: 'Ejikọbeghị usoro nkwenye ịkwụ ụgwọ echekwara.', close: 'Mechie', copied: 'E depụtaghachiri',
    roomEmpty: 'Ọ dịghị ihe ebe a.', roomCaption: 'I rutela ebe ihe na-adịghị.',
    language: 'Asụsụ', menu: 'Nchịkọta'
  }
};

const languages: { id: Language; label: string; native: string }[] = [
  { id: 'en', label: 'English', native: 'English' },
  { id: 'yo', label: 'Yorùbá', native: 'Yorùbá' },
  { id: 'ha', label: 'Hausa', native: 'Hausa' },
  { id: 'ig', label: 'Igbo', native: 'Igbo' },
];

function App() {
  const [lang, setLang] = useState<Language>('en');
  const [languageOpen, setLanguageOpen] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const [paymentOpen, setPaymentOpen] = useState(false);
  const [roomOpen, setRoomOpen] = useState(false);
  const [copied, setCopied] = useState(false);
  const t = useMemo(() => copy[lang], [lang]);

  const copyAccount = async () => {
    try {
      await navigator.clipboard.writeText('9010078100');
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      setCopied(false);
    }
  };

  const closeMenu = () => setMenuOpen(false);

  return (
    <div className="site-shell">
      <div className="announcement"><span className="live-dot" /> A VERY REAL WEBSITE ABOUT A VERY EMPTY ROOM <span className="announcement-end">EST. 2026</span></div>
      <header className="topbar">
        <a className="brand" href="#top" aria-label="NA JUST 1K home"><span className="brand-mark">N</span><span>NA JUST <b>1K</b><small>NOTHING, PROFESSIONALLY.</small></span></a>
        <nav className={menuOpen ? 'nav-links nav-open' : 'nav-links'}>
          <a href="#how" onClick={closeMenu}>{t.navHow}</a>
          <a href="#about" onClick={closeMenu}>{t.navAbout}</a>
          <a href="#faq" onClick={closeMenu}>{t.navFaq}</a>
          <button className="mobile-enter" onClick={() => { setPaymentOpen(true); closeMenu(); }}>{t.enter}<ArrowRight size={15}/></button>
        </nav>
        <div className="header-actions">
          <div className="language-wrap">
            <button className="language-button" onClick={() => setLanguageOpen(!languageOpen)} aria-expanded={languageOpen}><Globe2 size={15}/>{languages.find(l => l.id === lang)?.native}<ChevronDown size={13}/></button>
            {languageOpen && <div className="language-menu">{languages.map(l => <button key={l.id} onClick={() => { setLang(l.id); setLanguageOpen(false); }}>{l.native}{lang === l.id && <Check size={14}/>}</button>)}</div>}
          </div>
          <button className="button button-small" onClick={() => setPaymentOpen(true)}>{t.enter}<ArrowRight size={15}/></button>
          <button className="menu-toggle" onClick={() => setMenuOpen(!menuOpen)} aria-label="Toggle menu">{menuOpen ? <X/> : <Menu/>}</button>
        </div>
      </header>

      <main id="top">
        <section className="hero section-wrap">
          <div className="hero-copy">
            <div className="eyebrow"><span className="eyebrow-line"/> {t.eyebrow}</div>
            <h1>{t.headline.split('\n').map((line, i) => <span key={line}>{i > 0 && <br/>}{line}</span>)}</h1>
            <p className="hero-sub">{t.sub}</p>
            <div className="hero-actions">
              <a className="button" href="#how">{t.cta}<ArrowDown size={16}/></a>
              <span className="tiny-note"><ShieldCheck size={15}/> {t.note}</span>
            </div>
            <div className="hero-foot"><span>01 / 04</span><span className="hero-foot-line"/><span>THE VOID EXPERIENCE</span></div>
          </div>
          <div className="hero-art" aria-label="A mysterious empty black room with a golden doorway">
            <div className="art-grid"/>
            <div className="room-glow"/>
            <div className="room-frame"><div className="room-inner"><div className="room-light"/></div></div>
            <div className="floor-line"/>
            <div className="art-label art-label-top">NO CONTENT FOUND <span>●</span></div>
            <div className="art-label art-label-bottom">ROOM 000 <span>— EMPTY</span></div>
            <div className="art-cross">✳</div>
          </div>
          <div className="hero-price"><div><span>{t.priceLabel}</span><strong>{t.absurd}</strong><small>{t.absurdSub}</small></div><div className="price-stamp">JUST<br/><b>1K</b></div></div>
        </section>

        <section className="ticker" aria-label="Brand messages"><div className="ticker-track">{Array.from({length: 4}, (_, i) => <span key={i}>YOU DON REACH <i>✳</i> NOTHING DEY HERE <i>✳</i> YOU EXPECT WETIN? <i>✳</i> CONGRATULATIONS, NOTHING. <i>✳</i></span>)}</div></section>

        <section className="how-section section-wrap" id="how">
          <div className="section-heading"><div><span className="section-kicker">THE PROCESS / 001</span><h2>{t.howTitle}</h2></div><p>It’s not complicated.<br/>That’s the problem.</p></div>
          <div className="steps-grid">
            {[{n:'01',icon:'₦',title:t.step1,desc:t.desc1},{n:'02',icon:'✓',title:t.step2,desc:t.desc2},{n:'03',icon:'∅',title:t.step3,desc:t.desc3}].map(s => <article className="step-card" key={s.n}><div className="step-top"><span>{s.n} / STEP</span><span className="step-icon">{s.icon}</span></div><h3>{s.title}</h3><p>{s.desc}</p><div className="step-bottom"><span>NA JUST 1K</span><ArrowRight size={15}/></div></article>)}
          </div>
        </section>

        <section className="room-section">
          <div className="room-content section-wrap">
            <div className="room-copy"><span className="section-kicker">{t.roomTag} / 002</span><h2>{t.roomTitle}</h2><p>{t.roomSub}</p><button className="button button-outline" onClick={() => setRoomOpen(true)}>{t.roomButton}<DoorOpen size={16}/></button></div>
            <div className="room-preview"><div className="preview-ceiling"/><div className="preview-door"><div/></div><div className="preview-floor"/><span className="preview-coord">06° 27' N / 03° 23' E</span><span className="preview-status"><span className="live-dot"/> {t.roomTag}</span></div>
          </div>
        </section>

        <section className="about-section section-wrap" id="about">
          <div className="about-symbol"><Sparkles size={28}/><span>∅</span></div>
          <div className="about-copy"><span className="section-kicker">THE BIG QUESTION / 003</span><h2>{t.aboutTitle}</h2><p>{t.aboutText}</p><div className="transparency"><ShieldCheck size={19}/><span>{t.transparent}</span></div></div>
        </section>

        <section className="faq-section section-wrap" id="faq">
          <div className="section-heading"><div><span className="section-kicker">FREQUENTLY ASKED / 004</span><h2>{t.faqTitle}</h2></div><span className="faq-mark">?</span></div>
          <div className="faq-list">{[{q:t.q1,a:t.a1},{q:t.q2,a:t.a2},{q:t.q3,a:t.a3},{q:t.q4,a:t.a4},{q:t.q5,a:t.a5}].map((item,i) => <details className="faq-item" key={item.q}><summary><span className="faq-number">0{i+1}</span>{item.q}<ChevronDown size={17}/></summary><p>{item.a}</p></details>)}</div>
        </section>

        <section className="final-cta section-wrap"><div className="final-orb">∅</div><span className="section-kicker">YOU KNOW WHAT THIS IS.</span><h2>Curiosity brought you here.<br/><em>Nothing</em> is waiting.</h2><button className="button" onClick={() => setPaymentOpen(true)}>{t.enter}<ArrowRight size={16}/></button><p>₦1,000 · ONE TIME · NO SURPRISES</p></section>
      </main>

      <footer className="footer"><a className="brand" href="#top"><span className="brand-mark">N</span><span>NA JUST <b>1K</b><small>NOTHING, PROFESSIONALLY.</small></span></a><div className="footer-center"><span>{t.footerLine}</span><small>{t.footerSmall}</small></div><div className="footer-right"><span>MADE IN NIGERIA <i>✳</i></span><small>© 2026 NA JUST 1K</small></div></footer>

      {paymentOpen && <div className="modal-backdrop" onMouseDown={e => { if (e.target === e.currentTarget) setPaymentOpen(false); }}><section className="modal payment-modal" role="dialog" aria-modal="true" aria-labelledby="payment-title"><button className="modal-close" onClick={() => setPaymentOpen(false)} aria-label={t.close}><X/></button><span className="section-kicker">THE ENTRY DESK / ₦1K</span><h2 id="payment-title">{t.payTitle}</h2><p>{t.payText}</p><div className="payment-amount"><span>{t.minimum}</span><strong>₦1,000</strong><small>{t.transfer}</small></div><div className="account-card"><div><span>{t.account}</span><strong>OPay</strong></div><div className="account-number"><strong>9010078100</strong><button onClick={copyAccount} aria-label="Copy account number">{copied ? <Check size={17}/> : <Copy size={17}/>}</button></div><small>{copied ? t.copied : 'Transfer from any supported Nigerian bank'}</small><div className="account-name"><span>{t.accountName}</span><b>{t.accountNameValue}</b></div></div><div className="warning-note"><ShieldCheck size={18}/><span>{t.coming} Do not send money to this account until the account name, refund terms and live verification process are confirmed.</span></div><button className="button button-full button-disabled" disabled>PAYMENT NOT OPEN YET</button><button className="text-button" onClick={() => setPaymentOpen(false)}>{t.close}</button></section></div>}

      {roomOpen && <div className="modal-backdrop room-backdrop" onMouseDown={e => { if (e.target === e.currentTarget) setRoomOpen(false); }}><section className="empty-room" role="dialog" aria-modal="true"><button className="modal-close room-close" onClick={() => setRoomOpen(false)} aria-label={t.close}><X/></button><div className="empty-door"><div/></div><span className="room-empty-message">{t.roomEmpty}</span><p>{t.roomCaption}</p><span className="room-coordinates">LOCATION: NOWHERE / CONTENT: 0</span></section></div>}
    </div>
  );
}

export default App;
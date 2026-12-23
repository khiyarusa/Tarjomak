# Modern Menu & Navigation

> منوی مدرن، زنده و مرتب؛ نه خشک، نه قدیمی، نه شلوغ.

## Information architecture
Bottom navigation (4 destinations max): **خانه (Home) · تاریخچه (History) · واژه‌نامه (Glossary) · تنظیمات (Settings)**. Result is a full-screen flow above navigation. Home contains at most 3 primary actions: «ترجمه اسکرین‌شات», «انتخاب عکس», «ترجمه متن». Everything else is secondary and visually quieter.

## Home composition
- Animated gradient header with logo, pack status chip (offline ready / pack missing), language direction pill (fa↔en, fa↔ru, ru↔en).
- Big primary card for screenshot suggestion state (on/off, health check), import card, clipboard card.
- Recent translations horizontal strip (only if history on).
- Tips carousel (dismissible, max 3, never nagging).

## Menu behavior
- Navigation bar with morphing icons, spring indicator, labels always visible (no icon-only mystery meat).
- Overflow menus: rounded sheets, icon+label rows, destructive actions separated and colored.
- Settings grouped: زبان و ترجمه · پیشنهاد اسکرین‌شات · حریم خصوصی · مدل‌ها · ظاهر و حرکت · درباره. Each group header with icon; search in settings.
- Long-press shortcuts on app icon: ترجمه عکس، ترجمه متن، روشن/خاموش پیشنهاد.

## Anti-clutter rules (learned the hard way)
- One primary action per screen. No screen shows >7 tappable items above the fold except result blocks.
- Advanced options behind progressive disclosure; defaults are the beginner path.
- Every screen passes the “5-second test”: a new user can say what the screen does and what to tap next.

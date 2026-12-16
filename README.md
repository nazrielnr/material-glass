# Material Glass

Tema dan komponen dasar dari Material 3, bentuk dan geraknya memakai Liquid Glass ala Apple.

- **Skill:** `.claude/skills/material-glass/` (mulai dari `SKILL.md`). Mengikuti format [Agent Skills](https://agentskills.io/specification).
- **App showcase:** `app/`. Tiga tab: Komponen, Glass Lab, Motion.

```powershell
.\gradlew.bat installDebug
```

Skill otomatis terbaca Claude Code di folder ini. Untuk dipakai di project lain, salin folder `material-glass` ke `.claude/skills/` project tersebut, atau ke `~/.claude/skills/`.

Kit di `assets/kit/` adalah salinan dari `glass/`, `motion/`, `theme/`, `ui/`, `energy/`, dan `res/font/` milik app. Kalau kode di app diubah, salin ulang ke sana.

Untuk menilai kelancaran animasi, pakai build release: `.\gradlew.bat installRelease`.

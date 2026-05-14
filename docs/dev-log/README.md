# Dev Log — Card Battle

## Week 1 — Design (2026-04-28 – 2026-05-04)

Эхний долоо хоногт тоглоомын ерөнхий бүтэц болон UI/UX загварчлалыг хийлээ.

**Хийсэн зүйл:**
- Тоглоомын ерөнхий санааг тодорхойлсон. Hearthstone-аас мана систем, Slay the Spire-аас deck-building санааг авсан.
- 5 wireframe дэлгэц зурсан: Main menu, Battle screen, Card played animation, Game over, Card selection.
- 2 хэрэглэгчийн персона боловсруулсан.
- AttackCard, HealCard, BuffCard, CreatureCard-ын class diagram зурсан.
- Хоосон Java skeleton файлуудыг үүсгэсэн.

**Бэрхшээл:**
- ConsoleRenderer-ийн дэлгэцийн зохион байгуулалт тодорхойгүй байсан. HP bar ASCII-аар хэрхэн дүрслэх вэ гэдгийг шийдэх хэрэгтэй байлаа.

**Шийдэл:**
- `█░` тэмдэгтийг ашиглан HP bar хийхээр шийдсэн. 10 блок = 100% HP.

---

## Week 2 — Core Implementation (2026-05-05 – 2026-05-11)

**Хийсэн зүйл:**
- `Card` abstract class болон 3 subclass (AttackCard, HealCard, BuffCard) бичсэн.
- `Player`, `HumanPlayer`, `AIPlayer` класс хийсэн.
- `Deck` — 13 уникал картаар дүүргэсэн, shuffle/draw ажиллаж байна.
- `Game` — ээлжийн цикл ажиллаж байна. Player vs AI тоглоомыг туршилаа.
- `ConsoleRenderer` — HP bar, мана дэлгэц, карт анимаци нэмсэн.
- JUnit 5 тестүүд бичсэн — HP, damage, heal, mana, deck бүгд ажиллаж байна.

**Бэрхшээл:**
- `BuffCard`-ийн attack buff систем. `consumeAttackBuff()` хэрхэн `AttackCard.play()`-д холбох вэ?

**Шийдэл:**
- `AttackCard.play()` дотор `caster.consumeAttackBuff()` дуудаж buff-ыг damage-д нэмэхээр шийдсэн.

---

## Week 3 — Polish & Stretch (2026-05-12 – 2026-05-14)

**Хийсэн зүйл:**
- `CreatureCard` нэмсэн — талбарт үлдэж, ээлж бүрт довтолно.
- `GameSaver` — тоглоомын HP, ээлжийг файлд хадгалдаг болсон.
- `InsufficientManaException` — custom exception нэмсэн.
- AI стратеги сайжруулсан: HP бага үед heal карт сонгоно.
- Stretch тестүүд нэмсэн: CreatureCard, Save/Load, deck size.
- Bonus тестүүд: AI strategy, attack buff chain.
- UX writing audit хийсэн — бүх error message-ийг эелдэг болгосон.
- User testing — 3 найздаа тоглуулж, feedback авсан.

**Бэрхшээл:**
- `GameSaver.load()` дахь IOException handle хийх.
- Creatures battlefield дотор хэрхэн manage хийх.

**Шийдэл:**
- IOException-г catch хийж `null` буцаана, Game нь null-г шалгана.
- `Player`-т `List<CreatureCard> battlefield` нэмж, `deployCreature()` method-оор удирдана.

**Санал хүсэлт (user testing):**
- 3 найз тоглоосны дараа: "Карт сонгохдоо мана харагдах ёстой" → HUD-д мана тодоор харуулах болсон.
- "Game over дэлгэц хурдан алга болдог" → Thread.sleep нэмсэн.
- "AI хэт хурдан тоглодог" → AI ээлжийн delay нэмэгдүүлсэн (800ms).

---

## Final Reflection

Энэ бие даалтаар `abstract class`, `inheritance`, `polymorphism`, `exception handling`, `file I/O`, `collections` бүгдийг нэг тоглоомд хэрэгжүүлэх нь сонирхолтой байлаа. Хамгийн хэцүү хэсэг нь `CreatureCard`-ийн battlefield систем байсан — Player ба Game хоёрын хооронд хэрхэн state дамжуулах вэ гэдгийг шийдэхэд хэсэг хугацаа зарцуулсан. UI/UX талаас console тоглоом дизайнлах нь арай өвөрмөц туршлага болсон.

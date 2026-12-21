# Translation brief — reproductive-lifespan series (en → de/fr/es/pt)

You are translating ONE patient-facing ME/CFS blog post into ONE target language.
Faithfulness is the only objective. This is medical, patient-facing text with
deliberate epistemic hedging and patient-safety instructions.

## Output contract

- Source: `src/main/quarto/en/blog/posts/reproductive-lifespan/<slug>/index.qmd`
- Target: `src/main/quarto/<lang>/blog/posts/reproductive-lifespan/<slug>/index.qmd`
- Write the whole file in one pass. No placeholder, no summary, no "…", no TODO.
- Front matter (YAML between the `---` lines):
  - `title:` — use the exact title from the Title table below (do not invent one).
  - `description:` — translate the English description fully (all sentences).
  - `author:` — keep `Yannick Loth`.
  - `date:` — keep the English date byte-for-byte.
  - `categories:` — keep the English list unchanged (house convention: not translated).
  - `lang:` — `de`, `fr`, `es`, or `pt`.
- Body: paragraph-for-paragraph, heading-for-heading, list-for-list, identical order
  and identical count. No paragraph merged, split, dropped, reordered, or added.

## What must NOT change (fidelity gates check these)

- Citation keys: every `@Key` stays byte-identical, same count, same position.
- Links: every `](path)` target stays byte-identical. Translate only link TEXT.
  Where link text is a post title of this series, use the Title table translation.
- Numbers and units: `74%`, `919,614`, `1.61`, `1–2`, `15 µg/L`, `50 nmol/L`,
  `2,000–4,000 IU/day`, `p = 0.02`, `95% CI 1.02–1.67`, `3 ng/mL`, `>25 IU/L`.
  Keep decimal POINTS (the repo corpus uses points in all languages, including de/es/pt).
  Keep en dashes in ranges. Keep `µ`, `₂`, `α`, `–`.
- Certainty grades: `certainty 0.40` → translate the word, keep the number.
- Markdown structure: heading levels, `-` bullets, `1.` lists, `**bold**` spans,
  `*italic*` spans, `>` quotes, `---` rules. A bold span stays bold, over the
  equivalent words. Never add bold, never remove it.
- Section anchors/IDs if present.

## Voice and strength — the highest-risk failure

- Every hedge keeps its exact strength: `may`, `suggests`, `at certainty 0.20`,
  `unreplicated`, `in a nearby population, not in ME/CFS`, `has never been tested`.
  Do not strengthen and do not soften.
- Every patient-safety line keeps full force: `do not start`, `stop the supplement`,
  `call emergency services now`, `is an emergency`, `prescriber decision`,
  `never self-start`, `urgent assessment`. A softened warning is a critical defect.
- Negations, quantifiers (`all`, `most`, `none`, `only`), conditionals, comparisons,
  causal direction (`drives`, `is a consequence of`, `reverse causation`) must be
  transferred exactly. Watch `not` / `no` / `neither` / `unless`: the series uses
  ~160 "X, not Y" contrasts; each must stay a contrast.
- Add nothing: no explanatory notes, no disclaimers, no cultural additions.
- Cut nothing: not even a repeated phrase.

## Terminology — fixed, no variation

| Source | de | fr | es | pt |
|---|---|---|---|---|
| ME/CFS | ME/CFS | EM/SFC | EM/SFC | EM/SFC |
| CFS (bare) | CFS | SFC | SFC | SFC |
| chronic fatigue syndrome | Chronisches Erschöpfungssyndrom | syndrome de fatigue chronique | síndrome de fatiga crónica | síndrome de fadiga crónica |
| post-exertional malaise (PEM) | Post-Exertional Malaise (PEM) | malaise post-effort (PEM) | malestar post-esfuerzo (PEM) | mal-estar pós-esforço (PEM) |
| POTS / MCAS / AMH / FSH / DXA / CRP / TSH / VTE / RCT / HPA / 25(OH)D / H1 / H2 / FGF23 / IL-6 | keep the acronym; expand once at first use in target language | same | same | same |
| PCOS | PCOS (polyzystisches Ovarsyndrom) | SOPK (syndrome des ovaires polykystiques) | SOP (síndrome de ovario poliquístico) | SOP (síndrome dos ovários policísticos) |
| HRT | Hormontherapie (HT) | traitement hormonal (TH) | terapia hormonal (TH) | terapia hormonal (TH) |
| VTE | venöse Thromboembolie (VTE) | thromboembolie veineuse (VTE) | tromboembolismo venoso (VTE) | tromboembolismo venoso (VTE) |
| severe ME/CFS | schweres ME/CFS | EM/SFC sévère | EM/SFC grave | EM/SFC grave |
| the primary document | das Primärdokument | le document primaire | el documento primario | o documento primário |
| the laboratory flag | der Labor-Grenzwert | le seuil d'alerte du laboratoire | el umbral de alerta del laboratorio | o limiar de alerta do laboratório |
| hazard ratio / relative risk / odds ratio | Hazard Ratio (HR) / relatives Risiko (RR) / Odds Ratio (OR) | hazard ratio (HR) / risque relatif (RR) / odd ratio (OR) | hazard ratio (HR) / riesgo relativo (RR) / odds ratio (OR) | hazard ratio (HR) / risco relativo (RR) / odds ratio (OR) |
| premature ovarian insufficiency | vorzeitige Ovarinsuffizienz | insuffisance ovarienne prématurée | insuficiencia ovárica prematura | insuficiência ovárica prematura |
| ferrous sulphate | Ferrosulfat | sulfate ferreux | sulfato ferroso | sulfato ferroso |
| zoledronic acid | Zoledronsäure | acide zolédronique | ácido zolendrónico | ácido zoledrónico |
| sodium cromoglicate | Cromoglicinsäure | cromoglicate de sodium | cromoglicato disódico | cromoglicato dissódico |
| alendronate / risedronate | Alendronat / Risedronat | alendronate / risédronate | alendronato / risendronato | alendronato / risendronato |
| oestrogen/estrogen, estradiol, progesterone | Östrogen, Östradiol, Progesteron | œstrogène, estradiol, progestérone | estrógeno, estradiol, progesterona | estrogénio, estradiol, progesterona |

Register (matches the existing corpus): **de** = formal `Sie`. **fr** = `vous`, with a
space before `:` `!` `?` `;` (use a narrow no-break space or plain space, as the fr
corpus does). **es** = informal `tú` (the es corpus uses second person singular).
**pt** = pt-PT, `você` with third-person verb forms (`pode`, `suas`, not `podes`, `tuas`).

## Canonical recurring strings — use verbatim, this series repeats them

| English | de | fr | es | pt |
|---|---|---|---|---|
| I am not a doctor. | Ich bin kein Arzt. | Je ne suis pas médecin. | No soy médico. | Não sou médico. |
| First, a plain warning | Zuerst eine klare Warnung | D'abord, un avertissement clair | Primero, una advertencia clara | Primeiro, um aviso claro |
| The short version, if you only read one part | Die Kurzfassung, falls Sie nur einen Teil lesen | La version courte, si vous ne lisez qu'une partie | La versión corta, si solo lee una parte | A versão curta, se só ler uma parte |
| The bottom line | Die Kernaussage | L'essentiel | Lo esencial | O essencial |
| What would settle it | Was die Frage entscheiden würde | Ce qui trancherait | Qué lo resolvería | O que decidiria a questão |
| Next in this series: | Nächster Teil dieser Serie: | Article suivant de cette série : | A continuación en esta serie: | A seguir nesta série: |
| certainty 0.40 | Sicherheit 0.40 | certitude 0.40 | certeza 0.40 | certeza 0.40 |
| a study proposal, not a plan | ein Studienentwurf, kein Plan | une proposition d'étude, pas un plan | una propuesta de estudio, no un plan | uma proposta de estudo, não um plano |
| prescriber decision | Entscheidung der verschreibenden Person | décision du prescripteur | decisión del prescriptor | decisão do prescritor |
| call emergency services now | rufen Sie jetzt den Notruf | appelez maintenant les services d'urgence | llama ahora a los servicios de urgencia | ligue agora para os serviços de urgência |
| I am not a doctor, and this is not a supplement recommendation. | Ich bin kein Arzt, und das hier ist keine Nahrungsergänzungsempfehlung. | Je ne suis pas médecin, et ce qui suit n'est pas une recommandation de complément. | No soy médico, y esto no es una recomendación de suplementos. | Não sou médico, e isto não é uma recomendação de suplementos. |

Other headings: translate them faithfully in the target language, in the same plain
register. Keep the `##` level and the count.

## Style of the target prose

- Plain language, not academic. The English is written for a person who is sick and
  tired: short clauses, point first. Keep that.
- Translate idioms by meaning, never word-for-word (`a coin flip`, `the honest one`,
  `a character test`, `reads as`, `lands`, `names`, `sits at the flag`). If an idiom
  has no equivalent, render its meaning in plain words.
- No anglicism where the target language has the ordinary clinical word; keep the
  acronyms from the table above.
- Sentences with 3+ embedded clauses: split them at the same content boundaries the
  English uses, keeping every fact.

## Before you finish, check

1. `grep -c '@' source` == `grep -c '@' target` (same citation count).
2. Link target sets identical.
3. Headline count per level identical; paragraph count identical.
4. Every `**` pair preserved; no `**` count change.
5. `date:` and `categories:` byte-identical to source; `lang:` set.
6. No English sentence left untranslated (front matter and body).
7. The safety lines and the hedge strengths are intact and undiluted.

## Title table — use verbatim

| slug | de | fr | es | pt |
|---|---|---|---|---|
| reproductive-lifespan-series | Die reproduktive Lebensspanne — eine Serie über Hormone und ME/CFS | La durée de vie reproductive — une série sur les hormones et l'EM/SFC | La vida reproductiva — una serie sobre hormonas y EM/SFC | A vida reprodutiva — uma série sobre hormonas e EM/SFC |
| the-cycle-you-can-plan-around | Der Zyklus, um den Sie Ihren Alltag planen können — Symptomschübe, Lutealphase und ein Widerspruch, den niemand geklärt hat | Le cycle autour duquel vous pouvez organiser votre vie — poussées de symptômes, phase lutéale et une contradiction jamais tranchée | El ciclo alrededor del cual puedes planificar — brotes de síntomas, fase lútea y una contradicción que nadie resolvió | O ciclo à volta do qual pode planear — crises de sintomas, fase lútea e uma contradição que ninguém resolveu |
| your-cycle-is-a-drug-trial | Ihr Zyklus ist eine Medikamentenstudie, die Ihr Körper kostenlos durchführt — die Wirkung von Arzneimitteln über den Menstruationszyklus lesen | Votre cycle est un essai de médicament que votre corps mène gratuitement — lire la réponse aux médicaments au fil du cycle menstruel | Tu ciclo es un ensayo de medicamentos que tu cuerpo hace gratis — leer la respuesta a los fármacos a lo largo del ciclo menstrual | O seu ciclo é um ensaio com medicamentos que o corpo faz de graça — ler a resposta aos fármacos ao longo do ciclo menstrual |
| pregnancy-does-not-behave | Die Schwangerschaft verhält sich nicht so, wie man Ihnen erzählt — die 30/29/41-Verteilung bei ME/CFS | La grossesse ne se comporte pas comme on vous le raconte — la répartition 30/29/41 dans l'EM/SFC | El embarazo no se comporta como te cuentan — la división 30/29/41 en la EM/SFC | A gravidez não se comporta como lhe contam — a divisão 30/29/41 na EM/SFC |
| the-postpartum-window | Das Wochenbett-Fenster — warum ME/CFS-Schübe und Erkrankungsbeginn sich in den ersten sechs Monaten nach der Geburt häufen | La fenêtre du post-partum — pourquoi les poussées et les débuts d'EM/SFC se concentrent dans les six mois après l'accouchement | La ventana del posparto — por qué los brotes y los inicios de EM/SFC se concentran en los seis primeros meses tras el parto | A janela do pós-parto — porque é que as crises e os inícios de EM/SFC se concentram nos primeiros seis meses após o parto |
| the-eleven-year-gap | Die Elf-Jahre-Lücke — frühe Menopause bei ME/CFS, und was Sie tatsächlich testen lassen können | Le fossé de onze ans — ménopause précoce dans l'EM/SFC, et ce que vous pouvez réellement faire doser | La brecha de once años — menopausia precoz en la EM/SFC y lo que de verdad puede medirse | O intervalo de onze anos — menopausa precoce na EM/SFC e o que pode mesmo pedir para dosar |
| perimenopause-flare-or-progression | Perimenopause: Schub, Fortschreiten oder beides? — Verschlechterung mit 48 bei ME/CFS | Périménopause : poussée, aggravation, ou les deux ? — L'aggravation à 48 ans dans l'EM/SFC | Perimenopausia: ¿brote, progresión o ambos? — El empeoramiento a los 48 en la EM/SFC | Perimenopausa: crise, progressão, ou ambas? — O agravamento aos 48 na EM/SFC |
| hrt-safety-known-benefit-unknown | HT bei ME/CFS — die Sicherheit ist bekannt, der Nutzen nicht | TH et EM/SFC — la sécurité est connue, le bénéfice ne l'est pas | TH en la EM/SFC — la seguridad es conocida, el beneficio no | TH na EM/SFC — a segurança é conhecida, o benefício não |
| estrogen-progesterone-mast-cells | Östrogen, Progesteron und die Mastzelle — die beste Brücke zu MCAS, POTS und zyklusgebundenen Schüben | Œstrogène, progestérone et mastocyte — la meilleure passerelle vers le MCAS, le POTS et les poussées liées au cycle | Estrógeno, progesterona y el mastocito — el mejor puente hacia el MCAS, el SOP y los brotes ligados al ciclo | Estrogénio, progesterona e o mastócito — a melhor ponte para o MCAS, o POTS e as crises ligadas ao ciclo |
| endometriosis-linked-pcos-not | Endometriose ist mit ME/CFS verbunden. PCOS nicht. — eine Lektion in der Asymmetrie der Evidenz | L'endométriose est liée à l'EM/SFC. Le SOPK non. — une leçon sur l'asymétrie des preuves | La endometriosis está ligada a la EM/SFC. El SOP no. — una lección sobre la asimetría de la evidencia | A endometriose está ligada à EM/SFC. O SOP não. — uma lição sobre a assimetria da evidência |
| heavy-periods-iron-and-fatigue | Starke Blutungen, niedriger Eisenwert und Müdigkeit — der Ferritinwert, den Ihr Laborbericht nicht markiert | Règles abondantes, fer bas et fatigue — la ferritine que votre compte rendu de laboratoire ne signalera pas | Reglas abundantes, hierro bajo y fatiga — la cifra de ferritina que tu analítica no señalará | Menstruações abundantes, ferro baixo e fadiga — a ferritina que o seu exame não assinala |
| bones-when-you-cannot-move | Knochen, wenn Sie sich kaum bewegen können — Entlastung, Östrogenverlust und das Risiko, das niemand bei ME/CFS gemessen hat | Des os quand vous avez à peine la force de bouger — déchargement mécanique, perte d'œstrogènes et un risque jamais mesuré dans l'EM/SFC | Huesos cuando apenas puedes moverte — descarga mecánica, pérdida de estrógenos y un riesgo que nadie ha medido en la EM/SFC | Ossos quando mal se consegue mover — descarga mecânica, perda de estrogénios e um risco que ninguém mediu na EM/SFC |
| holding-the-model-loosely | Das Modell locker halten — das Modell der reproduktiven Lebensspanne und die drei Argumente dagegen | Garder le modèle à distance — le modèle de la durée de vie reproductive et les trois arguments contre lui | Sujetar el modelo con poco firmeza — el modelo de la vida reproductiva y los tres argumentos en su contra | Segurar o modelo com pouca firmeza — o modelo da vida reprodutiva e os três argumentos contra ele |

Note for es/pt: the `estrogen-progesterone-mast-cells` title in the table uses SOP for
PCOS, matching that language's term table. Use the table row verbatim.

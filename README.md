# NextVoice — Individual Feedback and Human-Centered Evidence

[English](README.md) · [Deutsch](README.de.md) · [Türkçe](README.tr.md) · [العربية](README.ar.md)

> This private repository is initialized from the Framework specification. Implementation, release and operational readiness require separate review. The original Framework material and history are preserved.
>
> [Source specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVoice/README.md) · [Planning and analysis](https://github.com/human-centered-computing/nextroadmap/tree/main/NextVoice)

> **Localization standard:** English is the canonical, default and fallback language; German, Turkish and Arabic are required selectable translations. Existing additional languages may be retained. See [HCC policy](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

**Purpose:** NextVoice is the proposed NextLife application for collecting **individual-level inputs**, including not only problems, complaints, ideas, objections and solution proposals, but also the **human-centered measurement data** necessary to evaluate whether institutional actions actually improve people's lives.

This folder defines a proposed module; **no NextVoice service, protected data store, survey API or NextResult integration has been implemented here**.

## Repository and module dependencies

- **Independent product repository:** [NextVoice](https://github.com/human-centered-computing/nextvoice)
- [Framework repository catalog](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.md)

**Related modules and repositories (design references; not proof of runtime integration):**

- [NextForm](https://github.com/human-centered-computing/nextform) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextForm/README.md)
- [NextTask](https://github.com/human-centered-computing/nexttask) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.md)
- [NextProject](https://github.com/human-centered-computing/nextproject) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.md)
- [NextResult](https://github.com/human-centered-computing/nextresult) · [Framework specification](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.md)

## Two complementary NextVoice uses

1. **Participation and feedback:** Let a person describe a problem, make a suggestion, propose a solution, request information, report an unmet need or challenge an institutional response.
2. **Human-centered measurement and follow-up:** When appropriate and lawful, collect an individual's experience **before, during and after** institutional action: the severity of a problem, time/financial burden, access, safety, usability, fairness, perceived change, unintended harm, satisfaction with process, and whether a problem recurs. Support both structured indicators and voluntary narrative evidence.

A person's survey response does **not always constitute a new complaint**. Keep `feedback` and `outcome_measurement` records distinct, with separate purposes, access rights and links to the relevant case when permitted.

## Which channel collects what?

| Question | Appropriate channel |
| --- | --- |
| One individual describes a problem, solution or personal experience | **NextVoice** |
| A person reports whether a completed task or project helped them | **NextVoice** |
| A defined cohort is asked the same structured questions for collective information | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.md) — group consultation/survey mode |
| A defined eligible group is asked to vote on an authorized choice | [NextVote](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextVote/README.md) — decision/voting mode |
| Evidence from these sources is analyzed for actual human outcomes | [NextResult](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/README.md) |

NextVote group surveys can collect individual answers within a cohort, but their **purpose is collective solicitation and analysis**; not every such question is a legally binding ballot. Voting secrecy rules may require complete separation from identifiable NextVoice records.

## Three-impact assessment and outcome loop

For each **feedback submission**, the responsible institution assesses: (1) a reasoned response, (2) whether a [NextTask](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextTask/README.md) assignment is needed, and (3) whether a [NextProject](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextProject/README.md) transformation project is warranted and authorized. **All three decisions are documented; tasks/projects are created only if justified.**

When a response, task, decision or project may have affected people, NextVoice can collect additional follow-up measures and testimonies. With appropriate authority and protections, those data flow to NextResult alongside NextVote group data and verified institutional records for evidence-based assessment. NextResult then returns authorized, understandable findings for review and follow-up.

## Proposed data categories and safeguards

- **Submission:** `input_id`, `input_type` (feedback / measurement), topic, accessible language/format, submitted time, responsible unit and participant visibility.
- **Feedback:** description, evidence, proposed remedy, triage and three-impact assessments, status, notices and contestation.
- **Measurement:** `measurement_id`, `case_or_intervention_ref`, instrument version, baseline/follow-up period, indicator definition, response, uncertainty, context and sampling/consent provenance.
- **Protection:** explicit purpose, applicable lawful basis, voluntary participation where relevant, minimization, access and retention controls, sensitive-data safeguards, ability to challenge inaccurate records, and separation of participant identity from analyses whenever feasible.

Human-centered measurement **must not be contingent on a person disclosing unnecessary identity information** or used to pressure people into positive reports. Record missing data and nonresponse. Do not conflate individual experience with population-wide causal proof.

## Human–AI collaboration

AI may help with language access, transcription, categorization, suggestion clustering and preliminary measurement quality checks under oversight. People define the questions and ethical boundaries, correct misclassifications, review harm signals and remain responsible for decisions. New AI or algorithm versions require documented testing, human approval and the possibility to roll back.

[NextResult's evaluation algorithm protocol](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextResult/EVALUATION_ALGORITHM.md) · [NextAgora Participatory Governance](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAgora/discussions/participatory-governance/README.md) · [NextLife](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.md)

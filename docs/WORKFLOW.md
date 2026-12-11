# NextVoice · Individual feedback and owner follow-up

[English](WORKFLOW.md) · [Türkçe](WORKFLOW.tr.md) · [Module page](../README.md)

**Verified local pilot · remaining phases proposed.** This documentation change is not evidence of a new runtime test or deployment.

![Workflow and stop condition](../assets/workflow.en.svg)

## Algorithm

1. **Submit and track one's own feedback.** Use authenticated `/nextvoice`; capture and show a real tracking reference. Keep the case owner isolated; retries do not create duplicate cases.
2. **Route to the responsible workspace.** Use scopes and active unit assignment for `/nextvoicecenter` and `/nextvoiceresponse`. Preserve owner-visible messages separately from unit or Center-only notes.
3. **Review response, process and project outcomes.** Assess the three pathways. Do not automatically create tasks or projects; authorization and implementation are separate from this pilot.
4. **Ask the registered owner about closure.** Center proposes a solution; the owner may confirm or request review. Owner use assessments may be declined, revised or withdrawn; Center cannot answer on their behalf.
5. **Retain history and evaluate safely.** Retain append-only follow-ups and scoped evidence revisions. NextResult receives versioned usefulness evidence; a self-report is not independently verified human impact.

## Stop condition

**Owner requests review or declines.** No fabricated consent or score.

## Proposed acceptance checks

- A different synthetic owner cannot read a case or hidden operator notes.
- A retry and append-only follow-up preserve the original case.
- A usefulness withdrawal does not change case closure and does not become a numeric score.

## Sources and scope

- Reviewed `main` commit: `290b1edf796d4bff5a7781fdc4987856b0ab5789`.
- [Product README](../README.md)
- [Local completion and evidence](https://github.com/human-centered-computing/nextroadmap/blob/main/NextVoice/COMPLETION.md)

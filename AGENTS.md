# Rules for work on my-guitar

- Every change follows the steps in [LIFECYCLE.md](https://github.com/rutkala-lab/spec-engine-template/blob/main/LIFECYCLE.md) on the main branch of the framework, and its [AGENTS.md](https://github.com/rutkala-lab/spec-engine-template/blob/main/AGENTS.md). Read the current text; nothing of it is copied here.
- What is specified, designed and approved for this app is in `.spec-engine/changes/my-guitar/`. `state.json` there says which steps are closed.
- `.github/workflows/steps.yml` checks the steps with the framework at one fixed commit. A newer one is taken by a pull request that changes that commit.
- This repository is public: no keys and nothing private.

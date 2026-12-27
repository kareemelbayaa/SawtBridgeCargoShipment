---
name: sawtbridge-coroutines-errors
description: Structured concurrency, Flow state, cancellation, and explicit error handling patterns for SawtBridge Android features. Use when implementing async repository or ViewModel work.
---

# Coroutines and errors in SawtBridge

- Tie screen work to `viewModelScope`; tie Compose effects to stable effect keys and lifecycle. Do not launch unstructured work from recomposition or block the main thread.
- Expose durable screen state through immutable `StateFlow` UI state. Use one-shot events for navigation or transient messages only when the feature's existing pattern calls for them.
- Preserve cancellation semantics: catch `CancellationException` only to rethrow it immediately. Never convert cancellation into an error result, empty list, or success-shaped fallback.
- Treat repository `Result`/Flow failures explicitly. Set loading state back on every completion path; surface a localized error and a retry path when safe. Do not use broad `catch(Throwable)` or silently discard failures.
- A submit operation should navigate or emit success only after the repository confirms success. Keep form values after failure; prevent duplicate in-flight submissions.
- Use typed failures or existing repository conventions to distinguish not-found, authorization, validation, and transient network errors. Do not leak raw exception text to users or invent a default entity when data is missing.
- Keep cancellation and actor/state guards in the domain or repository layer; UI disabling is helpful feedback, not enforcement.
- Test flows deterministically with `kotlinx-coroutines-test`, controlled dispatchers, and fake repositories. Avoid real delays and external services.

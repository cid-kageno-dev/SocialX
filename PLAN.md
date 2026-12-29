# SocialX AI plan

A milestone is done when CI passes, it has been checked on the Galaxy A36 and the owner approves it.

## M0: Foundation (done)
Modules, theme, navigation, first schema, key storage, CI and APK.

## M1: Contacts and memories (in progress)
- [x] Contact add, list, delete (builds in CI)
- [ ] Phone test of contacts
- [ ] Contact detail screen with relationship and notes
- [ ] Memory add, edit, approve, reject, delete; sensitive flag and permission
- [ ] Stable debug signing key kept in GitHub Secrets (never in the repo or an artifact)
- [ ] Tests for repositories and encryption

**Accept:** data survives restart and app update; only approved, permitted memories are prompt-eligible.

## M2: Conversations and language
- Conversation and message tables with a tested database migration
- Paste or share text into the app and mark who said what
- Detect English, Bangla, romanized Bangla, Hinglish and mixed text

**Accept:** a labelled sample set of each language is classified, with results recorded.

## M3: OCR gate (experiment before screen features)
- Compare on-device engines on real A36 screenshots with Bangla script, Latin text and mixed chats
- ML Kit does not read Bangla script, so test a separate engine (for example Tesseract)
- Measure accuracy, speed, memory use and APK size

**Accept:** the owner picks an engine from the results, or the screen design is changed.

## M4: AI replies
- Gemini and OpenAI providers, API key entry screen, INTERNET permission
- Privacy gate: show exactly what will be sent and require approval
- Suggestions and restyling in the conversation's language; copy only, no sending
- Clear handling of offline, bad key and rate limit errors

**Accept:** no request leaves the device without approval.

## M5: Screen understanding
- MediaProjection capture with consent for each session and the required foreground service
- OCR into messages, with sender and quoted reply detection from position
- Screenshots are discarded after reading

## M6: Floating assistant
- Overlay permission, floating button and reply panel
- Easy to pause and dismiss; check Samsung battery restrictions

## M7: Memory extraction and hardening
- Suggest memories from approved conversations; they start as pending
- Delete-all-data, backup exclusion check, release signing, accessibility and performance pass

## Open items
- This order was written from the agreed requirements. Check it against the originally approved architecture, including decisions D1 to D6.
- The original design had more tables than the two that exist. Define each when its milestone starts.
- Dependency injection (Hilt) is not added yet; add it only if wiring becomes hard to manage.

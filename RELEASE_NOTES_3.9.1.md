## PassAndroid-NU 3.9.1

### Fixed
- **Restoring a backup keeps your topics**: Passes you had archived, thrown in the trash, or sorted into your own topics come back to the same place. Before, every restored pass landed in "new" and the saved topics were lost.
- **One damaged pass no longer stops the app from opening**: If the phone switched off or the app was killed while a pass was being saved, the half-written file made the app crash on every start. The damaged pass is now read again from its original file where there is one, and the rest of the wallet opens as usual. Passes are now written to a separate file first, so an interrupted save leaves the previous version in place.
- **The "Pass moved to" message** speaks the language of the app (Slovak, Czech, German, Spanish) instead of always English.

### Good to know
- Backups made with earlier versions contain the topics, so restoring an old backup with 3.9.1 brings them back too.

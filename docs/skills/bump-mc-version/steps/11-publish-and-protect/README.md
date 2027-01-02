# Step 11: Publish the beta and protect the version branch

Only after [step 9](../9-release/README.md) has merged the release PR and recreated the version branch,
and the user has asked for the release.

1. **Publish.** `java-release.yml` runs on any pushed `Java-*` tag and reads `mod_version` and
   `minecraft_version` from `gradle.properties`, so tag the version branch tip the same way as
   earlier versions (check the previous one with
   `git for-each-ref refs/tags/Java-v<mod_version>+mc<previous_mc>`):
   ```
   git tag -a 'Java-v<mod_version>+mc<mc_version>' origin/<mc_version> -m 'ExtraBiomes <mod_version> for Minecraft <mc_version>'
   git push origin 'refs/tags/Java-v<mod_version>+mc<mc_version>'
   gh run watch <run-id> --exit-status
   ```
   This publishes to GitHub releases and the mod sites, so only do it when the user asks. Confirm
   every publish job in the run succeeded before reporting it done.

2. **Protect the version branch** with the same rules as the older ones (check an existing one
   with `gh api repos/finleyaubin/ExtraBiomes/branches/1.21.4/protection`): strict required
   `build` check, enforce admins, no force-push, no deletion.
   ```
   gh api -X PUT repos/finleyaubin/ExtraBiomes/branches/<mc_version>/protection --input - <<'JSON'
   {"required_status_checks":{"strict":true,"checks":[{"context":"build","app_id":15368}]},
    "enforce_admins":true,"required_pull_request_reviews":null,"restrictions":null,
    "allow_force_pushes":false,"allow_deletions":false}
   JSON
   ```
   While you're there, check `gh api repos/finleyaubin/ExtraBiomes/branches/<b> --jq .protected`
   for the other version branches too, since earlier bumps skipped this.

This step stays on the main thread (see [step 0.6](../0.6-subagent-orchestration/README.md)).

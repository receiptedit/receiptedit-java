# Publishing `com.receiptedit:receiptedit` to Maven Central

Nothing has been published. On 2026-12-25 `https://repo1.maven.org/maven2/com/receiptedit/` answered 404 and a Central search for `g:com.receiptedit` found nothing, so the group is unused.

Maven Central shows the POM's `<url>` (https://receiptedit.com/receipt-maker), organization, license, developer and SCM links on https://central.sonatype.com/artifact/com.receiptedit/receiptedit. The javadoc jar is also served by https://javadoc.io/doc/com.receiptedit/receiptedit after the first release.

Publishing goes through the Sonatype Central Portal (https://central.sonatype.com). The POM already has everything Central checks: name, description, url, license, developer, scm, a sources jar, a javadoc jar, GPG signing (in the `release` profile) and `central-publishing-maven-plugin` 0.12.0 (with `autoPublish` off, so you press Publish yourself).

## One-time setup

1. **GitHub repository.** Create the public repository `receiptedit/receiptedit-java` under the `receiptedit` GitHub account or organization and push the contents of this folder (the POM's `<scm>` already points there).
2. **Central Portal account.** Sign up at https://central.sonatype.com with hello@receiptedit.com (email and password, or "Sign in with GitHub" using the `receiptedit` account; never a personal account).
3. **Verify the namespace `com.receiptedit` by DNS.**
   1. In the Portal: Namespaces > Add Namespace > `com.receiptedit`. The Portal shows a verification key (a short random string).
   2. In Cloudflare DNS for receiptedit.com, add a **TXT** record: name `@` (the root, `receiptedit.com`), content = that verification key, TTL auto.
   3. Back in the Portal press Verify Namespace. It usually turns Verified within minutes. The TXT record can be deleted after it is verified.
4. **GPG key** (Central needs every file signed, and the public key on a key server):
   ```sh
   brew install gnupg
   gpg --quick-generate-key "ReceiptEdit <hello@receiptedit.com>" ed25519 sign 3y
   gpg --list-secret-keys --keyid-format long          # note the key ID after "ed25519/"
   gpg --keyserver keys.openpgp.org --send-keys <KEY_ID>
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   ```
   keys.openpgp.org emails hello@receiptedit.com a link; click it so the key shows the email. Keep a backup of the secret key (`gpg --export-secret-keys --armor <KEY_ID>`) somewhere safe and offline. Use a passphrase.
5. **Portal token.** In the Portal: your account > Generate User Token. Put it in `~/.m2/settings.xml` (never in this folder):
   ```xml
   <settings>
     <servers>
       <server>
         <id>central</id>
         <username>TOKEN_USERNAME</username>
         <password>TOKEN_PASSWORD</password>
       </server>
     </servers>
   </settings>
   ```
6. **Tools.** `brew install openjdk@21 maven` (any JDK 11 or newer builds it), and `export JAVA_HOME=/opt/homebrew/opt/openjdk@21` if `java` is not on the path.

## Publish

```sh
cd developer-sdks/java
mvn -q verify                                  # tests, javadoc, sources
RECEIPTEDIT_LIVE=1 mvn test -Dtest=LiveTest     # optional: free endpoints on receiptedit.com
mvn -P release deploy                           # signs with GPG and uploads to the Central Portal
```

`mvn -P release deploy` asks for the GPG passphrase (or set `MAVEN_GPG_PASSPHRASE`), builds the jar, sources jar, javadoc jar and POM, signs them, uploads one bundle and waits until the Portal has validated it. Then:

1. Open https://central.sonatype.com/publishing/deployments, check the deployment shows **Validated** and the file list (jar, sources, javadoc, pom, each with `.asc`, `.md5`, `.sha1`).
2. Press **Publish**. It reaches https://repo1.maven.org/maven2/com/receiptedit/receiptedit/ in about 15 to 30 minutes, and Central search a few hours later.

A released version can never be changed or deleted, so check the deployment before pressing Publish. If something is wrong, press Drop, fix it and deploy again.

## Dry run without the Portal

```sh
mvn -P release -Dgpg.skip=true verify     # checks the release profile resolves, no signing
mvn -P release verify                     # also signs (needs the GPG key); look in target/ for .asc files
```

## New versions

Change `<version>` in `pom.xml` and `VERSION` in `src/main/java/com/receiptedit/ReceiptEditClient.java` (it goes into the User-Agent), add a `CHANGELOG.md` entry, then publish as above. To have new versions go live without pressing Publish, set `<autoPublish>true</autoPublish>` in the POM.

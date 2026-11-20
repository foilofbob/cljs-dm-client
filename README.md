# cljs-dm-client

This is a [re-frame](https://github.com/day8/re-frame) application intended to be a web app that manages a D&D campaign.

The API code is located at [go-dm-api](https://github.com/foilofbob/go-dm-api)

### Features / Enchancements to Add
- Campaign Management
  - [x] Create new campaign
  - [ ] Delete campaign
- Campaign Setting management
  - Would be needed long term, but would require distinction of Admin rights
- User Authentication
  - [x] Login
  - [x] Session persistence
  - [x] Logout 
  - [ ] Reset password
  - [ ] Signup?
- Character Sheets
  - [ ] Add styling to indicate proficiency bonus
- NPC tracking
  - [x] Add field to differentiate NPCs 
  - [x] NPCs need a field to store level, since level drives proficiency bonus (Player level is calculated, NPCs aren't)
- Persist the most recently viewed location
  - [x] Tracked in session
- QoL Todos:
  - [ ] Edit / Delete locations
  - [ ] Edit / Delete misc. categories
  - [ ] Sort/filter spells
  - [ ] Fix error on adding misc. category
- Path to pagination: Most pages have multiple fetches, including a fetch of associated notes
  - Paginated results pattern
    - [ ] Implement backend pattern for endpoints
    - [ ] Common UI component for page navigation
  - Notes would then need to be scoped to the relevant associated entities
    - [ ] Include related notes directly in the fetch requests
      - [ ] How to handle multiple notes sets from different fetches?
      - [ ] New handler (versioned?) that parses the immediate data as well as the associated notes

## Getting Started


### Editor/IDE

Use your preferred editor or IDE that supports Clojure/ClojureScript development. See
[Clojure tools](https://clojure.org/community/resources#_clojure_tools) for some popular options, I used IntelliJ.

### Environment Setup
To setup the environment for this project, download [mise-en-place]() and then run `mise install` and `mise run node-install`. 

## Development

### Running the App

To start the app for local development: `mise run shadow ::: sass`

When `[:app] Build completed` appears in the output, browse to [http://localhost:8280/](http://localhost:8280/).

[`shadow-cljs`](https://github.com/thheller/shadow-cljs) will automatically push ClojureScript code changes to your browser on save. To prevent a few common issues, see
[Hot Reload in ClojureScript: Things to avoid](https://code.thheller.com/blog/shadow-cljs/2019/08/25/hot-reload-in-clojurescript.html#things-to-avoid).

Opening the app in your browser starts a [ClojureScript browser REPL](https://clojurescript.org/reference/repl#using-the-browser-as-an-evaluation-environment), to which you may now connect.

#### Connecting to the browser REPL from your editor

See [Shadow CLJS User's Guide: Editor Integration](https://shadow-cljs.github.io/docs/UsersGuide.html#_editor_integration).
Note that `npm run watch` runs `npx shadow-cljs watch` for you, and that this project's running build ids is
`app`, `browser-test`, `karma-test`, or the keywords `:app`, `:browser-test`, `:karma-test` in a Clojure context.

Alternatively, search the web for info on connecting to a `shadow-cljs` ClojureScript browser REPL
from your editor and configuration.

#### Connecting to the browser REPL from a terminal

1. Connect to the `shadow-cljs` nREPL:
    ```sh
    lein repl :connect localhost:8777
    ```
    The REPL prompt, `shadow.user=>`, indicates that is a Clojure REPL, not ClojureScript.

2. In the REPL, switch the session to this project's running build id, `:app`:
    ```clj
    (shadow.cljs.devtools.api/nrepl-select :app)
    ```
    The REPL prompt changes to `cljs.user=>`, indicating that this is now a ClojureScript REPL.
3. See [`user.cljs`](dev/cljs/user.cljs) for symbols that are immediately accessible in the REPL
without needing to `require`.

## Run over https
### Add domains to your etc/hosts files:
```
127.0.0.1 sidekickgm.local
127.0.0.1 api.sidekickgm.local
```
You'll need to update your local config with new host / origin values.

### Create cert
Install `mkcert`
```
brew install mkcert
```
OR
```
choco install mkcert
```
Then install CA:
```
mkcert -install
mkcert localhost 127.0.0.1 ::1
```

Add cert to keystore
```
mkcert -pkcs12 -p12-file ssl/cljs-dm-client.p12 sidekickgm.local "*.sidekickgm.local"
mkcert -cert-file ssl/cert.pem -key-file ssl/key.pem sidekickgm.local "*.sidekickgm.local"

keytool -importkeystore \
  -srckeystore ssl/cljs-dm-client.p12 \
  -srcstoretype PKCS12 \
  -srcstorepass changeit \
  -destkeystore ssl/keystore.jks \
  -deststorepass shadow-cljs
```


## Production

Build the app with the `prod` profile: `mise run release`

The `resources/public/js/compiled` directory is created, containing the compiled `app.js` and `manifest.edn` files.

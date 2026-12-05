# Postman tests

`objective-5.postman_collection.json` calls every Objective 5 endpoint (profiles, guild rank, messages, reviews, reports, admin quests, admin users) and checks each response: the status code, the error message, and the fields the React pages use.

## Run it

1. Start the backend with the default H2 profile, so the sample data is fresh:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

2. In Postman: **Import** > pick `objective-5.postman_collection.json`.
3. Right-click the collection > **Run collection** > **Run**. All requests should pass.

Run the whole collection in order, from a fresh start. Some requests change the data and later ones check it: Jamie gets suspended, then a request checks that Jamie can't send a message. To run it again, restart the backend first (H2 resets on every start).

To test a single request, run **2. Messages > Juan's conversations** first: it saves the quest and acceptance ids that the other requests use.

## Variables

The collection's **Variables** tab:

| Variable | Value | What it is |
|---|---|---|
| `baseUrl` | `http://localhost:8080/api` | Change the port if your backend runs elsewhere |
| `juanId` … `nicoId` | 1 to 8 | The sample users from `DevDataSeeder`: Juan 1, Mary 2, Carlo 3, Bea 4, Paolo 5, Jamie 6, Admin 7, Nico 8 (pending) |
| `missingId` | 9999 | An id that doesn't exist, for the 404 checks |

Quest, acceptance and report ids aren't typed in. The requests read them from earlier responses.

Until login exists (Objective 1), the person doing the action goes in the body or the query (`userId`, `senderId`, `reviewerId`, `adminId`).

## On Supabase

The ids only match on an empty database that the seeder just filled. On Supabase the data stays between runs, so the second run fails on things like "already reviewed". Use the H2 profile for this collection.

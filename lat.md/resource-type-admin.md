# Resource Type Admin

How the built-in `resource_type_admin` resource type grants permissions over every resource of another type, who manages it, and which routes check it.

All source links are pinned to Sam commit [`7b9cf724`](https://github.com/broadinstitute/sam/tree/7b9cf72472e9b96970f355985e825d0f54d9d2c4).

## Concept

A `resource_type_admin` resource named after a resource type is the logical parent of every resource of that type. Its policies reach all of them, existing and future.

For example, a policy on `resource_type_admin/workspace` can:

- grant actions on the admin resource itself, such as `admin_read_policies`, which Sam's admin routes check before acting on *any* workspace;
- grant `descendantPermissions` on resource type `workspace`, which apply to every workspace as if inherited from a parent. The Rawls service account holds the workspace `rawls` and `reader` roles this way.

This is narrower than the two global admin groups, which are checked against Google group membership rather than Sam policies ([`GoogleExtensions`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/google/GoogleExtensions.scala#L114-L122)):

- **Workbench admins**: members of `fc-admins@<apps domain>`, required by most `/api/admin/v1/user` and all `/api/admin/v2` routes (`asWorkbenchAdmin`).
- **Sam super admins**: members of `admin.superAdminsGroup` (`SUPER_ADMINS_GROUP`, a Google group set per deployment), required to manage `resource_type_admin` policies themselves (`asSamSuperAdmin`).

## Type definition

`resource_type_admin` is defined in [`reference.conf`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/resources/reference.conf#L7-L60) like any other type. Its name is hard-coded as `SamResourceTypes.resourceTypeAdminName`.

| Role | Actions |
| --- | --- |
| `owner` (the owner role) | `read_policies`, `alter_policies` |
| `admin` | `admin_read_policies`, `admin_add_member`, `admin_remove_member` |
| `support` | `admin_read_summary_information`, `admin_read_policies` |

Actions not in any role, granted directly as policy `actions`: `set_public`, `set_public::<policy>`, `share_policy::<policy>`, `read_policy::<policy>`, `admin_specify_acting_user` and `migrate`.

The `user` resource type ([`reference.conf`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/resources/reference.conf#L1903-L1913)) has no resources of its own. It exists only so that `resource_type_admin/user` can gate user support routes (`UserService.userTypeName`).

## Bootstrapping

Sam creates an admin resource for each resource type at startup, with an `owner` policy that has no members. Members come only from configuration or a super admin.

[`ResourceService.initResourceTypes`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/service/ResourceService.scala#L56-L83) upserts all configured resource types. For each type that is new or changed, it persists `resource_type_admin/<type>` with an empty `owner` policy, skipping validation and ignoring a 409 if the resource already exists. Startup fails if `resource_type_admin` itself is not configured.

So every admin resource starts with nobody on it, including those for types added by other teams such as Dockstore. Calling any admin route then returns 404 (see [[resource-type-admin#Resource Type Admin#Gotchas]]).

### Configured policies are re-applied on every boot

Policies listed under `resourceAccessPolicies` in `sam.conf` are overwritten at every startup, so hand edits to them do not survive a restart.

[`sam.conf`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/resources/sam.conf#L287-L449) defines, per resource type:

- `support`: `TERRA_SUPPORT_EMAIL_0` … `_19` with the `support` role, on `workspace`, `managed-group`, `billing-project`, `dataset`, `datasnapshot` and `user`. The emails are set per deployment.
- `rawls`: the Rawls service account, with descendant roles on `workspace`, `billing-project`, `spend-profile` (plus the `admin_specify_acting_user` action), `landing-zone`, `controlled-*-shared-workspace-resource` and `kubernetes-app(-shared)`.
- `system`: the Leonardo and WSM pet service accounts, with the descendant `system` role on `spend-profile`.

[`Boot.startup`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/Boot.scala#L75-L92) invites every configured member email that is not yet a user, then calls `upsertResourceAccessPolicies`, which uses `overwriteAdminPolicy` for admin types. Any failure is fatal. Policies with other names, such as a hand-made `admin` policy, are left alone.

[`PolicyEvaluatorService.initPolicy`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/service/PolicyEvaluatorService.scala#L24-L44) also creates `resource_type_admin/managed-group`'s `admin-notifier-set-public` policy. It is public and grants `set_public::admin-notifier`, which lets any group admin make their group's `admin-notifier` policy public.

## Effective-policy inheritance

Admin policies reach resources of the matching type through the effective-policy tables, as a parent's policies do, but by type rather than by `resource_parent_id`.

- When an admin policy is created, [`insertResourceTypeAdminEffectivePolicies`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/dataAccess/EffectivePolicyMutationStatements.scala#L463-L486) inserts an effective-policy row on the admin resource and on **every** resource of the type. On a type with many resources, such as `workspace`, creating a new admin policy is a large write.
- Its roles and actions are then expanded by `insertResourceTypeAdminEffectivePolicyRoles` and `...Actions`. Non-descendant permissions apply only on the admin resource; descendant ones only on resources of the type.
- When a resource is created, [`PostgresAccessPolicyDAO.createResource`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/dataAccess/PostgresAccessPolicyDAO.scala#L487-L497) copies in its type's admin policies via `populateResourceTypeAdminEffectivePolicies`.
- [`validateResourceTypeAdminDescendantPermissions`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/service/ResourceService.scala#L760-L770) rejects descendant permissions on any other type: `resource_type_admin/workspace` cannot grant roles on billing projects.

Updating an existing policy (`PostgresAccessPolicyDAO.overwritePolicy`) replaces its members, roles and actions in place. It always deletes and re-expands the policy's effective roles and actions, so even a members-only PUT does work proportional to the number of resources of the type.

## Routes

The admin routes in [`AdminRoutes`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/api/AdminRoutes.scala) fall into routes that check an action on `resource_type_admin/<type>` and routes for super admins.

### Routes gated by resource type admin actions

`requireAdminResourceAction` checks the action on `resource_type_admin/<type>`, where `<type>` is the type of the resource being acted on.

| Route | Action |
| --- | --- |
| `GET /api/admin/v1/resources/{type}/{id}/policies` | `admin_read_policies` |
| `PUT /api/admin/v1/resources/{type}/{id}/policies/{policy}/memberEmails/{email}` | `admin_add_member` |
| `DELETE /api/admin/v1/resources/{type}/{id}/policies/{policy}/memberEmails/{email}` | `admin_remove_member` |
| `GET /api/admin/v1/resources/{type}/{id}/authDomain` | `admin_read_summary_information` |
| `GET /api/admin/v1/groups/{group}/supportSummary` | `admin_read_summary_information` on `managed-group` |
| `GET /api/admin/v1/user/email/{email}/supportSummary` | `admin_read_summary_information` on `user` |

[`ResourceRoutes.putPublicFlag`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/api/ResourceRoutes.scala#L529-L549) also requires `set_public` or `set_public::<policy>` on the admin resource, on top of `alter_policies` or `share_policy::<policy>` on the resource itself.

### Resource type admin routes

Routes under `/api/admin/v1/resourceTypes/{type}` read and change the admin resource itself. All but the permission check need a Sam super admin.

| Route | Who | Effect |
| --- | --- | --- |
| `GET .../action/{action}` | any user | `true`/`false`: may the caller do `action` on `resource_type_admin/{type}`. Swagger `resourceTypeAdminPermission` |
| `GET .../policies` | super admin | List the admin resource's policies |
| `PUT .../policies/{policy}` | super admin | Create or **overwrite** a policy (`AccessPolicyMembershipRequest`), via `overwriteAdminPolicy`; 201 |
| `DELETE .../policies/{policy}` | super admin | Delete the policy; 204 |

`overwriteAdminPolicy` ([`ResourceService`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/service/ResourceService.scala#L579-L604)) fails with 400 unless every member email's domain is in `admin.allowedAdminEmailDomains`: the Google apps domain (`firecloud.org` in prod, `test.firecloud.org` elsewhere), Sam's service-account domain and `developer.gserviceaccount.com`.

### Guards against using the normal routes

`resource_type_admin` resources can only be changed through the routes above, so the type's own `owner` role (`alter_policies`, `read_policies`) has no effect through Sam's routes.

`withNonAdminResourceType` ([`SamModelDirectives`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/api/SamModelDirectives.scala#L48-L59)) returns 400 for `resource_type_admin` on the v1 and v2 resource routes, the admin resource routes and the favorite-resources user route. [`verifyBulkMembershipUpdateAccess`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/api/SecurityDirectives.scala#L216-L246) does the same for bulk membership updates.

## Gotchas

Behaviour that surprises operators of these routes.

- **404 means "no permission at all".** `requireAction` returns 404 "Resource resource_type_admin/X not found" when the caller has no action on the admin resource, and 403 only when they have some other action on it ([`SecurityDirectives`](https://github.com/broadinstitute/sam/blob/7b9cf72472e9b96970f355985e825d0f54d9d2c4/src/main/scala/org/broadinstitute/dsde/workbench/sam/api/SecurityDirectives.scala#L168-L194)).
- **Network restrictions apply.** As the comment in `adminResourceTypesRoutes` notes, `/api/admin` routes are meant to be reachable only from the Broad network. That is enforced by the deployment, not by Sam's code.
- **PUT is an overwrite.** Omitting an existing member removes them. Read the policy first.
- **Configured policies reset at boot.** Adding someone to `support` by hand lasts only until the next Sam restart; add them to `TERRA_SUPPORT_EMAIL_*` instead, or use a separately named policy.
- **Only allowed email domains.** A personal or `broadinstitute.org` email is rejected with 400; support staff use their `firecloud.org` account.
- **`support` cannot change memberships.** It grants read access only; adding or removing members needs the `admin` role.

Deployment-specific details (group names, network rules) and the step-by-step procedure for support staff are in the Broad-internal terra-kb repository, `lat.md/playbooks/sam-resource-type-admin.md`.

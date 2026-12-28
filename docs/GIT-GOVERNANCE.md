# Gouvernance Git HappiGuest

## Règles GitHub

- `main` est la branche de référence et ne doit pas recevoir de push direct.
- Une PR vers `main` doit passer le contrôle obligatoire `Merge gate`.
- Le contrôle attend les checks applicables au commit exact de la PR et échoue dès qu'un check échoue, est annulé ou expire.
- Les branches sources sont supprimées automatiquement par GitHub après fusion.
- Les merges doivent rester linéaires et passer par une PR.

## Worktrees locaux

GitHub ne peut pas supprimer les worktrees présents sur les ordinateurs des développeurs. Le dépôt fournit donc :

- `scripts/cleanup-merged-worktrees.ps1` : aperçu par défaut ; `-Apply` supprime uniquement les worktrees propres dont la branche distante a disparu et dont le commit est déjà dans `origin/main` ;
- `scripts/install-git-governance.ps1` : installe le hook `post-merge` dans le clone courant ;
- `.githooks/post-merge` : lance automatiquement le nettoyage après une fusion locale.

Un worktree modifié, la branche courante et `main` sont toujours protégés. Le nettoyage ne force jamais la suppression d'un worktree sale.

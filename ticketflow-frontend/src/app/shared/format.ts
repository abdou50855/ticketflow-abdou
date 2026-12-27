export function httpMessage(err: { status?: number; error?: { message?: string; detail?: string } }): string {
  switch (err.status) {
    case 400:
      return err.error?.detail ?? err.error?.message ?? 'Requête invalide (champ manquant ou date passée ?).';
    case 0:
      return 'Serveur injoignable (gateway arrêtée ?).';
    case 401:
      return 'Session expirée : reconnectez-vous.';
    case 403:
      return "Action refusée : vous n'avez pas le droit de faire cela.";
    case 404:
      return 'Introuvable.';
    case 409:
      return err.error?.detail ?? err.error?.message ?? 'Conflit (plus assez de places ?).';
    default:
      return err.error?.message ?? `Erreur ${err.status ?? ''}`.trim();
  }
}

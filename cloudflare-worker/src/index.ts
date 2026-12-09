/**
 * Worker de correos de Green Move (spec 003).
 *
 * Recibe del backend: POST con el header X-API-Key y el cuerpo { destinatario, asunto, mensaje }.
 * Envía el correo con SendGrid y responde:
 *   200 { enviado: true, mensaje: "Correo enviado a ..." }
 *   400 / 401 / 502 { enviado: false, error: "..." }
 *
 * Secretos (nunca en el código): WORKER_API_KEY y SENDGRID_API_KEY.
 * Variable: FROM_EMAIL, remitente verificado en SendGrid (wrangler.toml).
 */

export interface Env {
  WORKER_API_KEY: string;
  SENDGRID_API_KEY: string;
  FROM_EMAIL: string;
}

interface Correo {
  destinatario: string;
  asunto: string;
  mensaje: string;
}

export const SENDGRID_URL = "https://api.sendgrid.com/v3/mail/send";

const FORMATO_CORREO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method !== "POST") {
      return error(405, "Solo se acepta POST");
    }

    // 1. Solo el backend puede usar el Worker
    if (!claveValida(request.headers.get("X-API-Key"), env.WORKER_API_KEY)) {
      return error(401, "Clave del backend ausente o incorrecta");
    }

    // 2. Validar destinatario, asunto y mensaje
    let cuerpo: unknown;
    try {
      cuerpo = await request.json();
    } catch {
      return error(400, "El cuerpo debe ser un JSON válido");
    }
    const validacion = validar(cuerpo);
    if (typeof validacion === "string") {
      return error(400, validacion);
    }

    // 3. Enviar con SendGrid
    return enviarConSendGrid(validacion, env);
  },
};

/**
 * Compara la clave recibida con WORKER_API_KEY en tiempo constante.
 * Si el secreto no está configurado, rechaza siempre.
 */
export function claveValida(recibida: string | null, esperada: string | undefined): boolean {
  if (!esperada || recibida === null) {
    return false;
  }
  const a = new TextEncoder().encode(recibida);
  const b = new TextEncoder().encode(esperada);
  let diferencia = a.length ^ b.length;
  for (let i = 0; i < b.length; i++) {
    diferencia |= (a[i] ?? 0) ^ b[i];
  }
  return diferencia === 0;
}

/**
 * Devuelve el correo validado, o un texto con el error si falta un campo
 * o el destinatario no parece un correo.
 */
export function validar(cuerpo: unknown): Correo | string {
  if (typeof cuerpo !== "object" || cuerpo === null || Array.isArray(cuerpo)) {
    return "El cuerpo debe ser un objeto con destinatario, asunto y mensaje";
  }
  const datos = cuerpo as Record<string, unknown>;
  for (const campo of ["destinatario", "asunto", "mensaje"]) {
    const valor = datos[campo];
    if (typeof valor !== "string" || valor.trim() === "") {
      return `El campo ${campo} es obligatorio`;
    }
  }
  const destinatario = (datos.destinatario as string).trim();
  if (!FORMATO_CORREO.test(destinatario)) {
    return "El destinatario no es un correo válido";
  }
  return {
    destinatario,
    asunto: (datos.asunto as string).trim(),
    mensaje: datos.mensaje as string,
  };
}

/**
 * Pide el envío a SendGrid. SendGrid responde 202 si aceptó el correo;
 * cualquier otro código, o un error de red, se responde como 502.
 */
async function enviarConSendGrid(correo: Correo, env: Env): Promise<Response> {
  if (!env.SENDGRID_API_KEY || !env.FROM_EMAIL) {
    return error(502, "El servicio de correo no está configurado");
  }
  let respuesta: Response;
  try {
    respuesta = await fetch(SENDGRID_URL, {
      method: "POST",
      headers: {
        Authorization: `Bearer ${env.SENDGRID_API_KEY}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        personalizations: [{ to: [{ email: correo.destinatario }] }],
        from: { email: env.FROM_EMAIL },
        subject: correo.asunto,
        content: [{ type: "text/plain", value: correo.mensaje }],
      }),
    });
  } catch {
    return error(502, "No se pudo contactar al servicio de correo");
  }

  if (respuesta.status !== 202) {
    return error(502, `El servicio de correo rechazó el envío (HTTP ${respuesta.status})`);
  }
  return json(200, { enviado: true, mensaje: `Correo enviado a ${correo.destinatario}` });
}

function error(estado: number, mensaje: string): Response {
  return json(estado, { enviado: false, error: mensaje });
}

function json(estado: number, cuerpo: unknown): Response {
  return new Response(JSON.stringify(cuerpo), {
    status: estado,
    headers: { "Content-Type": "application/json; charset=utf-8" },
  });
}

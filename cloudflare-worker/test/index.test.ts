import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

import worker, { claveValida, SENDGRID_URL, type Env } from "../src/index";

// Valores de prueba: no son claves reales
const env: Env = {
  WORKER_API_KEY: "clave-de-prueba",
  SENDGRID_API_KEY: "sendgrid-de-prueba",
  FROM_EMAIL: "remitente@prueba.com",
};

const correoValido = {
  destinatario: "ana@correo.com",
  asunto: "Tu viaje fue aceptado",
  mensaje: "Tu viaje de Unicentro a Parque de la Vida fue aceptado por Carlos.",
};

function peticion(cuerpo: unknown, clave: string | null = env.WORKER_API_KEY, metodo = "POST"): Request {
  const headers: Record<string, string> = { "Content-Type": "application/json" };
  if (clave !== null) {
    headers["X-API-Key"] = clave;
  }
  return new Request("https://worker.prueba/", {
    method: metodo,
    headers,
    body: metodo === "GET" ? undefined : typeof cuerpo === "string" ? cuerpo : JSON.stringify(cuerpo),
  });
}

// fetch simulado: así las pruebas nunca llaman a SendGrid de verdad
const fetchSimulado = vi.fn<typeof fetch>();

beforeEach(() => {
  fetchSimulado.mockReset();
  fetchSimulado.mockResolvedValue(new Response(null, { status: 202 }));
  vi.stubGlobal("fetch", fetchSimulado);
});

afterEach(() => {
  vi.unstubAllGlobals();
});

// ---------- T2: clave del backend ----------

describe("clave del backend (401)", () => {
  it("sin el header X-API-Key responde 401", async () => {
    const respuesta = await worker.fetch(peticion(correoValido, null), env);

    expect(respuesta.status).toBe(401);
    expect(await respuesta.json()).toEqual({ enviado: false, error: "Clave del backend ausente o incorrecta" });
    expect(fetchSimulado).not.toHaveBeenCalled();
  });

  it("con una clave incorrecta responde 401", async () => {
    const respuesta = await worker.fetch(peticion(correoValido, "otra-clave"), env);

    expect(respuesta.status).toBe(401);
    expect(fetchSimulado).not.toHaveBeenCalled();
  });

  it("si WORKER_API_KEY no está configurada rechaza todo", async () => {
    const respuesta = await worker.fetch(peticion(correoValido, ""), { ...env, WORKER_API_KEY: "" });

    expect(respuesta.status).toBe(401);
  });

  it("claveValida compara exacto", () => {
    expect(claveValida("clave-de-prueba", "clave-de-prueba")).toBe(true);
    expect(claveValida("clave-de-prueb", "clave-de-prueba")).toBe(false);
    expect(claveValida("clave-de-prueba-x", "clave-de-prueba")).toBe(false);
    expect(claveValida(null, "clave-de-prueba")).toBe(false);
  });

  it("un método distinto de POST se rechaza", async () => {
    const respuesta = await worker.fetch(peticion(null, env.WORKER_API_KEY, "GET"), env);

    expect(respuesta.status).toBe(405);
  });
});

// ---------- T2: validación de campos (400) ----------

describe("validación de campos (400)", () => {
  for (const campo of ["destinatario", "asunto", "mensaje"] as const) {
    it(`sin ${campo} responde 400`, async () => {
      const cuerpo: Record<string, string> = { ...correoValido };
      delete cuerpo[campo];

      const respuesta = await worker.fetch(peticion(cuerpo), env);

      expect(respuesta.status).toBe(400);
      expect(await respuesta.json()).toEqual({ enviado: false, error: `El campo ${campo} es obligatorio` });
      expect(fetchSimulado).not.toHaveBeenCalled();
    });

    it(`con ${campo} vacío responde 400`, async () => {
      const respuesta = await worker.fetch(peticion({ ...correoValido, [campo]: "   " }), env);

      expect(respuesta.status).toBe(400);
    });
  }

  it("un destinatario que no parece correo responde 400", async () => {
    for (const destinatario of ["ana", "ana@correo", "ana correo@x.com", "@correo.com"]) {
      const respuesta = await worker.fetch(peticion({ ...correoValido, destinatario }), env);

      expect(respuesta.status).toBe(400);
      expect(await respuesta.json()).toEqual({ enviado: false, error: "El destinatario no es un correo válido" });
    }
    expect(fetchSimulado).not.toHaveBeenCalled();
  });

  it("un cuerpo que no es JSON responde 400", async () => {
    const respuesta = await worker.fetch(peticion("{ no es json"), env);

    expect(respuesta.status).toBe(400);
    expect(await respuesta.json()).toEqual({ enviado: false, error: "El cuerpo debe ser un JSON válido" });
  });

  it("la clave se revisa antes que los campos", async () => {
    const respuesta = await worker.fetch(peticion({}, "otra-clave"), env);

    expect(respuesta.status).toBe(401);
  });
});

// ---------- T3: envío por SendGrid (200 y 502) ----------

describe("envío por SendGrid", () => {
  it("una petición válida envía el correo y responde 200", async () => {
    const respuesta = await worker.fetch(peticion(correoValido), env);

    expect(respuesta.status).toBe(200);
    expect(await respuesta.json()).toEqual({ enviado: true, mensaje: "Correo enviado a ana@correo.com" });

    expect(fetchSimulado).toHaveBeenCalledTimes(1);
    const [url, opciones] = fetchSimulado.mock.calls[0];
    expect(url).toBe(SENDGRID_URL);
    expect(opciones?.method).toBe("POST");
    expect(opciones?.headers).toEqual({
      Authorization: "Bearer sendgrid-de-prueba",
      "Content-Type": "application/json",
    });
    expect(JSON.parse(opciones?.body as string)).toEqual({
      personalizations: [{ to: [{ email: "ana@correo.com" }] }],
      from: { email: "remitente@prueba.com" },
      subject: "Tu viaje fue aceptado",
      content: [{ type: "text/plain", value: correoValido.mensaje }],
    });
  });

  it("si SendGrid rechaza el envío responde 502", async () => {
    for (const codigo of [400, 401, 403, 500]) {
      fetchSimulado.mockResolvedValueOnce(new Response("{}", { status: codigo }));

      const respuesta = await worker.fetch(peticion(correoValido), env);

      expect(respuesta.status).toBe(502);
      expect(await respuesta.json()).toEqual({
        enviado: false,
        error: `El servicio de correo rechazó el envío (HTTP ${codigo})`,
      });
    }
  });

  it("un 200 de SendGrid no es el 202 esperado y responde 502", async () => {
    fetchSimulado.mockResolvedValueOnce(new Response("{}", { status: 200 }));

    const respuesta = await worker.fetch(peticion(correoValido), env);

    expect(respuesta.status).toBe(502);
  });

  it("si no se puede contactar a SendGrid responde 502", async () => {
    fetchSimulado.mockRejectedValueOnce(new TypeError("network error"));

    const respuesta = await worker.fetch(peticion(correoValido), env);

    expect(respuesta.status).toBe(502);
    expect(await respuesta.json()).toEqual({ enviado: false, error: "No se pudo contactar al servicio de correo" });
  });

  it("sin SENDGRID_API_KEY o FROM_EMAIL responde 502 sin llamar a SendGrid", async () => {
    for (const faltante of [{ SENDGRID_API_KEY: "" }, { FROM_EMAIL: "" }]) {
      const respuesta = await worker.fetch(peticion(correoValido), { ...env, ...faltante });

      expect(respuesta.status).toBe(502);
      expect(await respuesta.json()).toEqual({ enviado: false, error: "El servicio de correo no está configurado" });
    }
    expect(fetchSimulado).not.toHaveBeenCalled();
  });
});

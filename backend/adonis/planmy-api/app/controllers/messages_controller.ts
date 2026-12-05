import type { HttpContext } from '@adonisjs/core/http'
import db from '@adonisjs/lucid/services/db'

export default class MessagesController {
  /**
   * GET /api/v1/conversations/:id/messages
   *
   * get all the messages of a convo for a user
   */
  async index({ auth, params, response }: HttpContext) {
    const user = auth.getUserOrFail()
    const conversationId = params.id

    // checks message-user relationship
    const conversation = await db.rawQuery(
      `
        SELECT c.id
        FROM conversations c
        JOIN events e ON e.id = c.event_id
        WHERE c.id = ?
          AND e.user_id = ?
      `,
      [conversationId, user.id]
    )

    if (conversation.rows.length === 0) {
      return response.notFound({
        message: 'Conversazione non trovata',
      })
    }

    // gets messages in chronological order
    const result = await db.rawQuery(
      `
        SELECT
          m.id,
          m.conversation_id AS "conversationId",
          m.sender_type AS "senderType",
          m.text,
          m.created_at AS "createdAt"
        FROM messages m
        WHERE m.conversation_id = ?
        ORDER BY m.created_at ASC, m.id ASC
      `,
      [conversationId]
    )

    return response.json(result.rows)
  }

  /**
   * POST /api/v1/conversations/:id/messages
   *
   * creates a message in the convo
   */
  async store({ auth, params, request, response }: HttpContext) {
    const user = auth.getUserOrFail()
    const conversationId = params.id

    const { text } = request.only(['text'])

    // validate message
    if (
      typeof text !== 'string' ||
      text.trim().length === 0 ||
      text.length > 5000
    ) {
      return response.badRequest({
        message: 'Il messaggio deve contenere da 1 a 5000 caratteri',
      })
    }

    // checks that the converation belongs to the user
    const conversation = await db.rawQuery(
      `
        SELECT c.id
        FROM conversations c
        JOIN events e ON e.id = c.event_id
        WHERE c.id = ?
          AND e.user_id = ?
      `,
      [conversationId, user.id]
    )

    if (conversation.rows.length === 0) {
      return response.notFound({
        message: 'Conversazione non trovata',
      })
    }

    // add message
    const result = await db.rawQuery(
      `
        INSERT INTO messages (
          conversation_id,
          sender_type,
          text
        )
        VALUES (?, 'USER', ?)
        RETURNING
          id,
          conversation_id AS "conversationId",
          sender_type AS "senderType",
          text,
          created_at AS "createdAt"
      `,
      [conversationId, text.trim()]
    )

    return response.created(result.rows[0])
  }
}
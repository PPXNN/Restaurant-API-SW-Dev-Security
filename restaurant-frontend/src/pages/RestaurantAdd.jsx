import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'

export default function RestaurantAdd() {
  const [name, setName] = useState('')
  const [rating, setRating] = useState('')
  const [location, setLocation] = useState('')

  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  async function handleRestaurantAdd(e) {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      await api.post('/api/restaurants', {
        name,
        rating: Number(rating),
        location,
      })

      // After a successful add → back to the list
      navigate('/restaurant')
    } catch (err) {
      console.error(err)
      const data = err.response?.data
      if (data && typeof data === 'object') setError(Object.values(data).join(', '))
      else setError(data || 'Adding a restaurant failed. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={{ padding: '2rem', maxWidth: 400, margin: '0 auto' }}>
      <h1>Add Restaurant</h1>

      <form onSubmit={handleRestaurantAdd} style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
        <input
          type="text"
          placeholder="Name"
          value={name}
          onChange={e => setName(e.target.value)}
          required
        />

        <input
          type="number"
          step="0.1"
          min="1"
          max="5"
          placeholder="Rating (1-5)"
          value={rating}
          onChange={e => setRating(e.target.value)}
          required
        />

        <input
          type="text"
          placeholder="Location"
          value={location}
          onChange={e => setLocation(e.target.value)}
          required
        />

        <button type="submit" disabled={loading}>
          {loading ? 'Adding Restaurant…' : 'Add Restaurant'}
        </button>

        {error && <div style={{ color: 'red' }}>{error}</div>}
      </form>
    </div>
  )
}
